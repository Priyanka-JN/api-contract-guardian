# Dashboard (frontend)

Plain HTML/CSS/JavaScript in `src/main/resources/static/` - no npm, no build step.
Spring Boot serves it, so it runs on the same port as the backend.

## Run
    ./mvnw spring-boot:run      (Windows: mvnw.cmd spring-boot:run)
Open http://localhost:8080/

## Demo flow
1. Consumers tab -> "Add demo consumers for User API" (Mobile HIGH, Web HIGH, Admin LOW)
2. Analyze Contract tab -> "Load demo scenario" -> "Analyze Contract"
3. Analysis History tab -> see the saved analysis

## Files
- static/index.html   page layout (3 tabs)
- static/css/style.css styling
- static/js/app.js     calls the REST endpoints and draws the results

## Backend change
ContractAnalysisController now saves each analysis through AnalysisHistoryService
and returns "historyId" in the response. Nothing else in the backend was changed.
