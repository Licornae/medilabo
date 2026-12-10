package com.medilabo.assessment.exception;

import com.medilabo.assessment.dto.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RiskAssessmentNotDefinedException.class)
    public ResponseEntity<ErrorDto> handleRiskAssessmentNotDefined(
            RiskAssessmentNotDefinedException exception) {

        return ResponseEntity.status(422)
                .body(new ErrorDto(exception.getMessage()));
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<ErrorDto> handlePatientNotFound(
            PatientNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorDto(exception.getMessage()));
    }
}
