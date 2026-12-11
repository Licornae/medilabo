package com.medilabo.frontend.exception;

public class RiskAssessmentException extends RuntimeException {

    private RiskAssessmentException(String message, Throwable cause) {
        super(message, cause);
    }

    public static RiskAssessmentException notDefined(Throwable cause) {

        return new RiskAssessmentException("L’évaluation des risques n’est pas définie pour ce patient.", cause);
    }

    public static RiskAssessmentException unavailable(Throwable cause) {

        return new RiskAssessmentException("L’évaluation des risques est temporairement indisponible.", cause);
    }
}
