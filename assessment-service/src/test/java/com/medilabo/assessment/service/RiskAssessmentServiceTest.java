package com.medilabo.assessment.service;

import com.medilabo.assessment.exception.RiskAssessmentNotDefinedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class RiskAssessmentServiceTest {

    private RiskAssessmentService riskAssessmentService;

    @BeforeEach
    public void setUp() {
        riskAssessmentService = new RiskAssessmentService();
    }

    @Test
    public void shouldReturnNoneWhenNoTriggerIsFound() {

        List<String> notes = List.of(
                "Le patient déclare qu'il se sent très bien"
        );

        String result = riskAssessmentService.assess(notes, 59, "F");

        assertThat(result).isEqualTo("None");
    }

    @Test
    public void shouldReturnBorderlineForPatientOver30WithThreeTriggers() {

        List<String> notes = List.of(
                "Le patient déclare qu'il ressent beaucoup de stress au travail " +
                        "Il se plaint également que son audition est anormale dernièrement",

                "Le patient déclare avoir fait une réaction aux médicaments au cours des 3 derniers mois " +
                        "Il remarque également que son audition continue d'être anormale"
        );

        String result = riskAssessmentService.assess(notes, 40, "M");

        assertThat(result).isEqualTo("Borderline");
    }

    @Test
    public void shouldReturnInDangerForManUnder30WithThreeTriggers() {

        List<String> notes = List.of(
                "Le patient déclare qu'il fume depuis peu",
                "Le patient déclare qu'il est fumeur et qu'il a cessé de fumer l'année dernière " +
                        "Il se plaint également de crises d’apnée respiratoire anormales " +
                        "Tests de laboratoire indiquant un taux de cholestérol LDL élevé"
        );

        String result = riskAssessmentService.assess(notes, 22, "M");

        assertThat(result).isEqualTo("InDanger");
    }

    @Test
    public void shouldReturnInDangerForWomanUnder30WithFourTriggers() {

        List<String> notes = List.of(
                "Le patient présente un poids anormal",
                "Le taux de cholestérol est élevé",
                "Le patient présente une réaction aux médicaments"
        );

        String result = riskAssessmentService.assess(notes, 25, "F");

        assertThat(result).isEqualTo("InDanger");
    }

    @ParameterizedTest
    @ValueSource(ints = {6, 7})
    public void shouldReturnInDangerForPatientOver30(int triggerCount) {

        List<String> triggers = List.of(
                "Hémoglobine A1C",
                "Microalbumine",
                "Taille",
                "Poids",
                "Anormal",
                "Cholestérol",
                "Réaction"
        );

        List<String> notes = triggers.subList(0, triggerCount);

        String result = riskAssessmentService.assess(notes, 45, "M");

        assertThat(result).isEqualTo("InDanger");
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 6})
    public void shouldReturnEarlyOnsetForManUnder30(int triggerCount) {

        List<String> triggers = List.of(
                "Hémoglobine A1C",
                "Microalbumine",
                "Taille",
                "Poids",
                "Anormal",
                "Cholestérol"
        );

        List<String> notes = triggers.subList(0, triggerCount);

        String result = riskAssessmentService.assess(notes, 25, "M");

        assertThat(result).isEqualTo("EarlyOnset");
    }

    @ParameterizedTest
    @ValueSource(ints = {7, 8})
    public void shouldReturnEarlyOnsetForWomanUnder30(int triggerCount) {

        List<String> triggers = List.of(
                "Hémoglobine A1C",
                "Microalbumine",
                "Taille",
                "Poids",
                "Anormal",
                "Cholestérol",
                "Réaction",
                "Anticorps"
        );

        List<String> notes = triggers.subList(0, triggerCount);

        String result = riskAssessmentService.assess(notes, 25, "F");

        assertThat(result).isEqualTo("EarlyOnset");
    }

    @ParameterizedTest
    @ValueSource(ints = {8, 9})
    public void shouldReturnEarlyOnsetForPatientOver30(int triggerCount) {

        List<String> triggers = List.of(
                "Hémoglobine A1C",
                "Microalbumine",
                "Taille",
                "Poids",
                "Anormal",
                "Cholestérol",
                "Réaction",
                "Anticorps",
                "Rechute"
        );

        List<String> notes = triggers.subList(0, triggerCount);

        String result = riskAssessmentService.assess(notes, 45, "M");

        assertThat(result).isEqualTo("EarlyOnset");
    }

    @Test
    public void shouldReturnNoneForReferencePatient() {

        List<String> notes = List.of(
                "Le patient déclare qu'il 'se sent très bien' Poids égal ou inférieur au poids recommandé"
        );

        String result = riskAssessmentService.assess(notes, 59, "F");

        assertThat(result).isEqualTo("None");
    }

    @Test
    public void shouldReturnEarlyOnsetForReferencePatient() {

        List<String> notes = List.of(
                "Le patient déclare qu'il lui est devenu difficile de monter les escaliers " +
                        "Il se plaint également d’être essoufflé Tests de laboratoire indiquant que les anticorps sont élevés Réaction aux médicaments",

                "Le patient déclare qu'il a mal au dos lorsqu'il reste assis pendant longtemps",

                "Le patient déclare avoir commencé à fumer depuis peu Hémoglobine A1C supérieure au niveau recommandé",

                "Taille, Poids, Cholestérol, Vertige et Réaction"
        );

        String result = riskAssessmentService.assess(notes, 24, "F");

        assertThat(result).isEqualTo("EarlyOnset");
    }

    @ParameterizedTest
    @CsvSource({
            "25, M, 1",
            "25, M, 2",
            "25, M, 4",
            "25, F, 1",
            "25, F, 2",
            "25, F, 3",
            "25, F, 5",
            "25, F, 6",
    })
    public void shouldThrowExceptionWhenRiskAssessmentIsNotDefined(
            int age, String gender, int triggerCount) {

        List<String> triggers = List.of(
                "Hémoglobine A1C",
                "Microalbumine",
                "Taille",
                "Poids",
                "Anormal",
                "Cholestérol",
                "Réaction",
                "Anticorps"
        );

        List<String> notes = triggers.subList(0, triggerCount);

        assertThatThrownBy(() ->
                riskAssessmentService.assess(notes, age, gender)
        ).isInstanceOf(RiskAssessmentNotDefinedException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "0, None",
            "1, None",
            "2, Borderline",
            "5, Borderline",
            "6, InDanger",
            "7, InDanger",
            "8, EarlyOnset",
            "9, EarlyOnset"
    })
    public void shouldAssessPatientExactly30YearsOld(
            int triggerCount, String expectedRisk) {

        List<String> triggers = List.of(
                "Hémoglobine A1C",
                "Microalbumine",
                "Taille",
                "Poids",
                "Anormal",
                "Cholestérol",
                "Réaction",
                "Anticorps",
                "Rechute"
        );

        List<String> notes = triggers.subList(0, triggerCount);

        String result = riskAssessmentService.assess(notes, 30, "M");

        assertThat(result).isEqualTo(expectedRisk);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "HÉMOGLOBINE A1C",
            "MICROALBUMINE",
            "TAILLE",
            "POIDS",
            "FUMEUR",
            "FUMEUSE",
            "ANORMAL",
            "CHOLESTÉROL",
            "VERTIGE",
            "VERTIGES",
            "RECHUTE",
            "RÉACTION",
            "ANTICORPS"
    })
    public void shouldDetectEachTriggerRegardlessOfCase(String trigger) {

        String otherTrigger = "POIDS".equals(trigger)
                ? "Taille"
                : "Poids";

        List<String> notes = List.of(trigger, otherTrigger);

        String result = riskAssessmentService.assess(notes, 45, "F");

        assertThat(result).isEqualTo("Borderline");
    }

    @Test
    public void shouldDetectTriggersWithoutAccents() {

        List<String> notes = List.of(
                "Hemoglobine A1C",
                "reaction",
                "cholesterol"
        );

        String result = riskAssessmentService.assess(notes, 25, "M");

        assertThat(result).isEqualTo("InDanger");
    }

    @Test
    public void shouldDetectTriggersWithoutAccentsRegardlessOfCase() {

        List<String> notes = List.of(
                "HEMOGLOBINE A1C",
                "REACTION",
                "CHOLESTEROL"
        );

        String result = riskAssessmentService.assess(notes, 45, "F");

        assertThat(result).isEqualTo("Borderline");
    }

    @Test
    public void shouldCountAccentedAndUnaccentedTriggerOnlyOnce() {

        List<String> notes = List.of(
                "Réaction",
                "reaction",
                "REACTION",
                "Cholesterol"
        );

        String result = riskAssessmentService.assess(notes, 45, "F");

        assertThat(result).isEqualTo("Borderline");
    }

}
