/* API Contract Guardian dashboard
   Plain JavaScript, no build step. Served by Spring Boot from /static,
   so it calls the backend on the same origin (no CORS setup needed). */

// ---------- Scoring rules (must match ContractAnalysisController) ----------
// Used only to EXPLAIN the score the backend returned.
const SCORE_RULES = {
  breakingChange: 40,
  consumer: { CRITICAL: 40, HIGH: 30, MEDIUM: 20, LOW: 10 },
  highAt: 70,
  mediumAt: 40
};

const DEMO = {
  apiName: "User API",
  oldContract: { id: "integer", name: "string", email: "string", age: "integer" },
  newContract: { id: "integer", name: "string", age: "string" }
};
const DEMO_CONSUMERS = [
  { name: "Mobile Application", team: "Mobile Team", criticality: "HIGH", apiName: "User API" },
  { name: "Web Application", team: "Web Team", criticality: "HIGH", apiName: "User API" },
  { name: "Admin Dashboard", team: "Admin Team", criticality: "LOW", apiName: "User API" }
];

const $ = (id) => document.getElementById(id);
let allConsumers = [];
let allHistory = [];

// ---------- Helpers ----------
function esc(value) {
  return String(value ?? "").replace(/[&<>"']/g, (c) =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

async function api(path, options = {}) {
  const res = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...options
  });
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch (e) { data = text; }
  if (!res.ok) {
    const msg = (data && (data.message || data.error)) || (typeof data === "string" && data) || ("HTTP " + res.status);
    throw new Error(msg);
  }
  return data;
}

let toastTimer;
function toast(message, isError = false) {
  const el = $("toast");
  el.textContent = message;
  el.className = "toast" + (isError ? " error" : "");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.add("hidden"), 3200);
}

function badge(level) {
  const l = String(level || "").toUpperCase();
  return `<span class="badge b-${esc(l)}">${esc(l || "-")}</span>`;
}

function formatDate(value) {
  if (!value) return "-";
  const d = Array.isArray(value)
    ? new Date(value[0], value[1] - 1, value[2], value[3] || 0, value[4] || 0, value[5] || 0)
    : new Date(value);
  return isNaN(d) ? String(value) : d.toLocaleString();
}

function fieldFrom(change) {
  const m = /'([^']+)'/.exec(change) || /(?:field|type):\s*(\S+)/i.exec(change);
  return m ? m[1] : "field";
}

function classifyChange(text) {
  const t = text.toLowerCase();
  if (t.includes("removed")) return { cls: "t-removed", tag: "Removed" };
  if (t.includes("added")) return { cls: "t-added", tag: "Added" };
  if (t.includes("changed type") || t.includes("changed field type")) return { cls: "t-modified", tag: "Modified" };
  if (t.includes("semantic")) return { cls: "t-semantic", tag: "Semantic" };
  return { cls: "t-modified", tag: "Change" };
}

function levelFor(score) {
  if (score >= SCORE_RULES.highAt) return "HIGH";
  if (score >= SCORE_RULES.mediumAt) return "MEDIUM";
  return "LOW";
}

// ---------- Tabs ----------
document.querySelectorAll(".tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((b) => b.classList.toggle("active", b === btn));
    ["analyze", "consumers", "history"].forEach((name) =>
      $("tab-" + name).classList.toggle("hidden", name !== btn.dataset.tab));
    if (btn.dataset.tab === "history") loadHistory();
    if (btn.dataset.tab === "consumers") loadConsumers();
  });
});

// ---------- Health ----------
async function checkHealth() {
  const pill = $("healthPill");
  try {
    await api("/api/health");
    pill.textContent = "Backend online";
    pill.className = "pill pill-up";
  } catch (e) {
    pill.textContent = "Backend offline";
    pill.className = "pill pill-down";
  }
}

// ---------- Statistics ----------
async function loadStats() {
  try {
    const s = await api("/api/history/statistics");
    $("statTotal").textContent = s.totalAnalyses;
    $("statBreaking").textContent = s.breakingAnalyses;
    $("statHigh").textContent = s.highRiskAnalyses;
    $("statMedium").textContent = s.mediumRiskAnalyses;
    $("statLow").textContent = s.lowRiskAnalyses;
  } catch (e) { /* leave placeholders */ }
}

// ---------- Consumers ----------
async function loadConsumers() {
  try {
    allConsumers = await api("/api/consumers");
  } catch (e) {
    toast("Could not load consumers: " + e.message, true);
    allConsumers = [];
  }
  $("statConsumers").textContent = allConsumers.length;
  const names = [...new Set(allConsumers.map((c) => c.apiName).filter(Boolean))];
  $("apiNameList").innerHTML = names.map((n) => `<option value="${esc(n)}">`).join("");
  renderConsumers();
}

async function renderConsumers() {
  const filter = $("consumerFilter").value.trim();
  let rows = allConsumers;
  let hint = "";
  if (filter) {
    // Uses the impact endpoint: consumers registered for exactly this API name.
    try {
      rows = await api("/api/impact/" + encodeURIComponent(filter));
      hint = `Registered consumers potentially affected by changes to “${filter}”: ${rows.length}`;
    } catch (e) { rows = []; }
  }
  $("consumerRows").innerHTML = rows.length
    ? rows.map((c) => `<tr>
        <td>${esc(c.id)}</td><td><strong>${esc(c.name)}</strong></td>
        <td>${esc(c.team)}</td><td>${esc(c.apiName)}</td><td>${badge(c.criticality)}</td></tr>`).join("")
    : `<tr><td colspan="5" class="empty">No consumers found. Register one above.</td></tr>`;
  $("consumerHint").textContent = hint;
}

$("consumerFilter").addEventListener("input", () => { clearTimeout(window._cf); window._cf = setTimeout(renderConsumers, 250); });

$("consumerForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const body = {
    name: $("cName").value.trim(),
    team: $("cTeam").value.trim(),
    criticality: $("cCrit").value,
    apiName: $("cApi").value.trim()
  };
  try {
    await api("/api/consumers", { method: "POST", body: JSON.stringify(body) });
    toast("Consumer registered");
    $("consumerForm").reset();
    $("cCrit").value = "HIGH";
    await loadConsumers();
  } catch (err) { toast("Could not register consumer: " + err.message, true); }
});

$("seedBtn").addEventListener("click", async () => {
  let added = 0;
  for (const c of DEMO_CONSUMERS) {
    const exists = allConsumers.some((x) => x.name === c.name && x.apiName === c.apiName);
    if (exists) continue;
    try { await api("/api/consumers", { method: "POST", body: JSON.stringify(c) }); added++; }
    catch (err) { toast("Failed: " + err.message, true); return; }
  }
  toast(added ? `${added} demo consumer(s) registered` : "Demo consumers already exist");
  await loadConsumers();
});

// ---------- Analyze ----------
function showAnalyzeError(msg) {
  const el = $("analyzeError");
  el.textContent = msg;
  el.classList.toggle("hidden", !msg);
}

function parseContract(text, label) {
  let obj;
  try { obj = JSON.parse(text); }
  catch (e) { throw new Error(`${label} is not valid JSON. ${e.message}`); }
  if (obj === null || typeof obj !== "object" || Array.isArray(obj))
    throw new Error(`${label} must be a JSON object like { "id": "integer" }.`);
  for (const [k, v] of Object.entries(obj)) {
    if (typeof v !== "string")
      throw new Error(`${label}: the value of "${k}" must be a type name in quotes, e.g. "string" or "integer".`);
  }
  return obj;
}

$("loadDemoBtn").addEventListener("click", () => {
  $("apiName").value = DEMO.apiName;
  $("oldContract").value = JSON.stringify(DEMO.oldContract, null, 2);
  $("newContract").value = JSON.stringify(DEMO.newContract, null, 2);
  showAnalyzeError("");
});

$("analyzeBtn").addEventListener("click", async () => {
  showAnalyzeError("");
  const apiName = $("apiName").value.trim();
  if (!apiName) return showAnalyzeError("Please enter an API name.");
  let oldContract, newContract;
  try {
    oldContract = parseContract($("oldContract").value, "Old contract");
    newContract = parseContract($("newContract").value, "New contract");
  } catch (e) { return showAnalyzeError(e.message); }

  const btn = $("analyzeBtn");
  btn.disabled = true; btn.textContent = "Analyzing…";
  try {
    const result = await api("/api/contracts/analyze", {
      method: "POST",
      body: JSON.stringify({ apiName, oldContract, newContract })
    });
    renderResults(result);
    toast("Analysis complete and saved to history");
    loadStats();
    loadConsumers();
  } catch (e) {
    showAnalyzeError("Analysis failed: " + e.message);
  } finally {
    btn.disabled = false; btn.textContent = "Analyze Contract";
  }
});

function buildReasons(result) {
  const reasons = [];
  if (result.breaking) reasons.push({ text: "Breaking change detected", pts: SCORE_RULES.breakingChange });
  (result.affectedConsumers || []).forEach((c) => {
    const key = String(c.criticality || "").toUpperCase();
    reasons.push({
      text: `${c.name} (${key || "unknown"} criticality) affected`,
      pts: SCORE_RULES.consumer[key] ?? 10
    });
  });
  const sum = reasons.reduce((a, r) => a + r.pts, 0);
  return sum === result.riskScore ? reasons : null; // only show if it matches the backend's number
}

function buildRecommendations(result) {
  const recs = [];
  const changes = result.changes || [];
  changes.forEach((c) => {
    const f = fieldFrom(c);
    const t = c.toLowerCase();
    if (t.includes("removed"))
      recs.push(`Confirm no consumer still reads “${f}”. Keep it (marked deprecated) or release the change as a new API version.`);
    else if (t.includes("changed type"))
      recs.push(`Check how consumers parse “${f}”. Keep the old type or publish the new type under a new version.`);
    else if (t.includes("added"))
      recs.push(`“${f}” is an addition. Verify that strict-schema consumers tolerate unknown fields.`);
  });
  (result.semanticChanges || []).forEach((s) =>
    recs.push("Review the meaning change with consumer teams: " + s.replace(/^Semantic change:\s*/i, "")));
  const urgent = (result.affectedConsumers || []).filter((c) =>
    ["HIGH", "CRITICAL"].includes(String(c.criticality).toUpperCase()));
  if (urgent.length)
    recs.push("Notify before deployment: " + urgent.map((c) => `${c.name} (${c.team})`).join(", ") + ".");
  if (result.breaking)
    recs.push("If backward compatibility is required, consider publishing this change as a new API version.");
  if (!recs.length) recs.push("No action needed based on the detected changes. Do a normal regression check.");
  return [...new Set(recs)];
}

function renderResults(r) {
  const changes = r.changes || [];
  const semantic = r.semanticChanges || [];
  const consumers = r.affectedConsumers || [];
  const highCount = consumers.filter((c) => ["HIGH", "CRITICAL"].includes(String(c.criticality).toUpperCase())).length;
  const level = String(r.riskLevel || levelFor(r.riskScore)).toUpperCase();
  const pct = Math.max(0, Math.min(100, r.riskScore));
  const reasons = buildReasons(r);

  const changeItems = [...changes, ...semantic].map((c) => {
    const k = classifyChange(c);
    return `<li class="${k.cls}"><span class="tag">${k.tag}</span><span>${esc(c)}</span></li>`;
  }).join("") || `<li><span>No changes detected.</span></li>`;

  const consumerRows = consumers.length
    ? consumers.map((c) => `<tr><td><strong>${esc(c.name)}</strong></td><td>${esc(c.team)}</td><td>${badge(c.criticality)}</td></tr>`).join("")
    : `<tr><td colspan="3" class="empty">No consumers registered for “${esc(r.apiName)}”.</td></tr>`;

  const reasonHtml = reasons
    ? `<ul class="reason-list">${reasons.map((x) => `<li><span>${esc(x.text)}</span><span class="pts">+${x.pts}</span></li>`).join("")}</ul>
       <div class="reason-total"><span>Total</span><span>${esc(r.riskScore)}</span></div>`
    : `<p class="muted">Score breakdown unavailable for this result.</p>`;

  $("results").innerHTML = `
    <div class="status-banner ${r.breaking ? "breaking" : "safe"}">
      <span class="icon">${r.breaking ? "⚠️" : "✅"}</span>
      <div><strong>${r.breaking ? "BREAKING CHANGE" : "NO BREAKING CHANGE DETECTED"}</strong>
      ${esc(r.apiName)} · ${changes.length} structural, ${semantic.length} semantic change(s)</div>
    </div>

    <div class="result-grid">
      <div class="card gauge-card">
        <h2>Risk</h2>
        <div class="gauge level-${esc(level)}" style="--pct:${pct}">
          <div class="gauge-inner"><span class="gauge-score">${esc(r.riskScore)}</span><span class="gauge-sub">risk score</span></div>
        </div>
        ${badge(level)}
        <p class="muted" style="margin-top:12px">Affected consumers: <strong>${consumers.length}</strong><br>
        High / critical: <strong>${highCount}</strong></p>
      </div>

      <div class="card">
        <h2>Detected changes</h2>
        <ul class="change-list">${changeItems}</ul>

        <h3>Registered consumers potentially affected</h3>
        <div class="table-wrap"><table>
          <thead><tr><th>Consumer</th><th>Team</th><th>Criticality</th></tr></thead>
          <tbody>${consumerRows}</tbody></table></div>
      </div>
    </div>

    <div class="result-grid" style="grid-template-columns:1fr 1fr">
      <div class="card">
        <h2>Why this score?</h2>
        ${reasonHtml}
        <p class="note">Thresholds: LOW &lt; ${SCORE_RULES.mediumAt} ≤ MEDIUM &lt; ${SCORE_RULES.highAt} ≤ HIGH.</p>
      </div>
      <div class="card">
        <h2>What to review before deployment</h2>
        <ul class="rec-list">${buildRecommendations(r).map((x) => `<li>${esc(x)}</li>`).join("")}</ul>
        <p class="note">Rule-based suggestions generated from the detected changes.</p>
      </div>
    </div>

    <div class="card">
      <h2>Summary</h2>
      <div class="explanation">${esc(r.explanation)}</div>
    </div>`;
  $("results").classList.remove("hidden");
  $("results").scrollIntoView({ behavior: "smooth", block: "start" });
}

// ---------- History ----------
async function loadHistory() {
  try {
    allHistory = await api("/api/history");
  } catch (e) {
    toast("Could not load history: " + e.message, true);
    allHistory = [];
  }
  renderHistory();
}

function renderHistory() {
  const q = $("historySearch").value.trim().toLowerCase();
  const lvl = $("historyLevel").value;
  const rows = allHistory
    .filter((h) => (!q || String(h.apiName).toLowerCase().includes(q)) && (!lvl || String(h.riskLevel).toUpperCase() === lvl))
    .sort((a, b) => b.id - a.id);

  $("historyRows").innerHTML = rows.length
    ? rows.map((h) => `
      <tr class="clickable" data-id="${esc(h.id)}">
        <td>${esc(h.id)}</td>
        <td><strong>${esc(h.apiName)}</strong></td>
        <td>${h.breaking ? '<span class="badge b-BREAKING">BREAKING</span>' : '<span class="badge b-SAFE">SAFE</span>'}</td>
        <td>${badge(h.riskLevel)} <span class="muted">${esc(h.riskScore)}</span></td>
        <td>${(h.changes || []).length + (h.semanticChanges || []).length}</td>
        <td>${esc(formatDate(h.analyzedAt))}</td>
        <td><button class="btn btn-danger" data-del="${esc(h.id)}" type="button">Delete</button></td>
      </tr>
      <tr class="detail hidden" id="detail-${esc(h.id)}"><td colspan="7">
        <ul class="change-list">${[...(h.changes || []), ...(h.semanticChanges || [])].map((c) => {
          const k = classifyChange(c);
          return `<li class="${k.cls}"><span class="tag">${k.tag}</span><span>${esc(c)}</span></li>`;
        }).join("") || "<li>No changes recorded.</li>"}</ul>
      </td></tr>`).join("")
    : `<tr><td colspan="7" class="empty">No analyses yet. Run one from the “Analyze Contract” tab.</td></tr>`;
  $("historyHint").textContent = rows.length ? `${rows.length} record(s). Click a row to see its changes.` : "";
}

$("historyRows").addEventListener("click", async (e) => {
  const del = e.target.closest("[data-del]");
  if (del) {
    const id = del.dataset.del;
    if (!confirm("Delete analysis #" + id + "?")) return;
    try {
      await api("/api/history/" + encodeURIComponent(id), { method: "DELETE" });
      toast("Deleted analysis #" + id);
      await loadHistory(); loadStats();
    } catch (err) { toast("Delete failed: " + err.message, true); }
    return;
  }
  const row = e.target.closest("tr.clickable");
  if (row) $("detail-" + row.dataset.id)?.classList.toggle("hidden");
});
$("historySearch").addEventListener("input", renderHistory);
$("historyLevel").addEventListener("change", renderHistory);
$("refreshHistory").addEventListener("click", () => { loadHistory(); loadStats(); });

// ---------- Start ----------
checkHealth();
loadStats();
loadConsumers();
$("loadDemoBtn").click();
