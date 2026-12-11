package com.medilabo.assessment.exception;

public class RiskAssessmentNotDefinedException extends RuntimeException {
    public RiskAssessmentNotDefinedException() {
        super("L’évaluation des risques n’est pas définie pour ce patient.");
    }
}
