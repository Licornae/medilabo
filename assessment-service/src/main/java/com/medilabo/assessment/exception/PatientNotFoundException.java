package com.medilabo.assessment.exception;

public class PatientNotFoundException extends RuntimeException {

    public PatientNotFoundException(Throwable cause) {
        super("Patient introuvable.", cause);
    }
}