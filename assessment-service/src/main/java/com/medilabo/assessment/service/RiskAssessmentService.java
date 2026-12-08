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

        if (age >= 30) {
            return assessOlderPatient(triggerCount);
        }
        return switch (gender == null ? "" : gender.toUpperCase(Locale.ROOT)) {
            case "M" -> assessYoungMan(triggerCount);
            case "F" -> assessYoungWoman(triggerCount);
            default -> throw new RiskAssessmentNotDefinedException();
        };
    }

    private String assessOlderPatient(int triggerCount) {

        return switch (triggerCount) {

            // Hypothèse métier provisoire liée à TestNone.
            case 1 -> "None";

            case 2, 3, 4, 5 -> "Borderline";

            case 6, 7 -> "InDanger";

            default -> {
                if (triggerCount >= 8) {
                    yield "EarlyOnset";
                }

                throw new RiskAssessmentNotDefinedException();
            }
        };
    }

    private String assessYoungMan(int triggerCount) {

        if (triggerCount == 3) {
            return "InDanger";
        }

        if (triggerCount >= 5) {
            return "EarlyOnset";
        }

        throw new RiskAssessmentNotDefinedException();
    }

    private String assessYoungWoman(int triggerCount) {

        if (triggerCount == 4) {
            return "InDanger";
        }

        if (triggerCount >= 7) {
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
