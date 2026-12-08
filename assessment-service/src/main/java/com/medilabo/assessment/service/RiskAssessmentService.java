package com.medilabo.assessment.service;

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
            "Vertiges",
            "Rechute",
            "Réaction",
            "Anticorps");

    public String assess(List<String> notes, int age, String gender) {
        int triggerCount = countTriggers(notes);

        if (triggerCount == 0 ) {
            return "None";
        }

        if (age > 30 && triggerCount >= 2 && triggerCount <= 5) {
            return "Borderline";
        }

        if (age < 30 && "M".equalsIgnoreCase(gender) && triggerCount == 3) {
            return "InDanger";
        }

        if (age < 30 && "F".equalsIgnoreCase(gender) && triggerCount == 4) {
            return "InDanger";
        }

        if (age > 30 && triggerCount >= 6 && triggerCount <= 7) {
            return "InDanger";
        }

        if (age < 30 && "M".equalsIgnoreCase(gender) && triggerCount >= 5) {
            return "EarlyOnset";
        }

        if (age < 30 && "F".equalsIgnoreCase(gender) && triggerCount >= 7) {
            return "EarlyOnset";
        }

        if (age > 30 && triggerCount >= 8) {
            return "EarlyOnset";
        }

        return "None";
    }

    private int countTriggers(List<String> notes) {

        int count = 0;

        for (String note : notes) {

            String normalizedNote = note.toLowerCase(Locale.ROOT);

            for (String trigger : TRIGGERS) {

                String normalizedTrigger = trigger.toLowerCase(Locale.ROOT);

                int index = 0;

                while ((index = normalizedNote.indexOf(normalizedTrigger, index)) != -1) {
                    count++;
                    index += normalizedTrigger.length();
                }
            }
        }
        return count;
    }
}
