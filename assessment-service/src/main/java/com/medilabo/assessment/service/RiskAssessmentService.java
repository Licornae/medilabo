package com.medilabo.assessment.service;

import com.medilabo.assessment.exception.RiskAssessmentNotDefinedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class RiskAssessmentService {

    private static final List<String> TRIGGERS = List.of(
            "Hémoglobine A1C",
            "Microalbumine",
            "Taille",
            "Poids",
            "Fumeur",
            "Fumeuse",
            "Anormal",
            "Cholestérol",
            "Vertige",
            "Rechute",
            "Réaction",
            "Anticorps");

    // Hypothèse métier : les patients âgés exactement de 30 ans
    // sont inclus dans la catégorie des patients de 30 ans et plus.
    public String assess(List<String> notes, int age, String gender) {
        int triggerCount = countTriggers(notes);

        if (triggerCount == 0 ) {
            return "None";
        }

        if (age >= 30 && triggerCount == 1) {
            return "None";
        }

        if (age >= 30 && triggerCount >= 2 && triggerCount <= 5) {
            return "Borderline";
        }

        if (age < 30 && "M".equalsIgnoreCase(gender) && triggerCount == 3) {
            return "InDanger";
        }

        if (age < 30 && "F".equalsIgnoreCase(gender) && triggerCount == 4) {
            return "InDanger";
        }

        if (age >= 30 && triggerCount >= 6 && triggerCount <= 7) {
            return "InDanger";
        }

        if (age < 30 && "M".equalsIgnoreCase(gender) && triggerCount >= 5) {
            return "EarlyOnset";
        }

        if (age < 30 && "F".equalsIgnoreCase(gender) && triggerCount >= 7) {
            return "EarlyOnset";
        }

        if (age >= 30 && triggerCount >= 8) {
            return "EarlyOnset";
        }
        throw new RiskAssessmentNotDefinedException();
    }

    private int countTriggers(List<String> notes) {

        int count = 0;

        List<String> normalizedNotes = notes.stream()
                .map(note -> note.toLowerCase(Locale.ROOT))
                .toList();

        for (String trigger : TRIGGERS) {

            String normalizedTrigger = trigger.toLowerCase(Locale.ROOT);

            for (String note : normalizedNotes) {
                if (note.contains(normalizedTrigger)) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }
}
