package com.guardian.apicontractguardian.contract;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SemanticAnalysisService {

    public List<String> detectSemanticChanges(
            Map<String, String> oldContract,
            Map<String, String> newContract) {

        List<String> semanticChanges = new ArrayList<>();

        for (String field : oldContract.keySet()) {

            if (!newContract.containsKey(field)) {
                continue;
            }

            String oldValue = oldContract.get(field);
            String newValue = newContract.get(field);

            // Detect common semantic changes
            if (field.equalsIgnoreCase("status")) {

                if (oldValue.equalsIgnoreCase("active")
                        && newValue.equalsIgnoreCase("enabled")) {

                    semanticChanges.add(
                            "Semantic change: status meaning changed from " +
                            "'active' to 'enabled'"
                    );
                }

                if (oldValue.equalsIgnoreCase("inactive")
                        && newValue.equalsIgnoreCase("disabled")) {

                    semanticChanges.add(
                            "Semantic change: status meaning changed from " +
                            "'inactive' to 'disabled'"
                    );
                }
            }

            if (field.equalsIgnoreCase("role")) {

                if (oldValue.equalsIgnoreCase("user")
                        && newValue.equalsIgnoreCase("customer")) {

                    semanticChanges.add(
                            "Semantic change: role meaning changed from " +
                            "'user' to 'customer'"
                    );
                }
            }
        }

        return semanticChanges;
    }
}
