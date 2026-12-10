package com.medilabo.assessment.exception;

import com.medilabo.assessment.dto.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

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

    @ExceptionHandler({HttpServerErrorException.class,
                    ResourceAccessException.class})
    public ResponseEntity<ErrorDto> handleServiceUnavailable() {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorDto("Le service d’évaluation des risques est temporairement indisponible."));
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ErrorDto> handleUpstreamClientError() {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ErrorDto("Impossible de récupérer les données nécessaires à l’évaluation."));
    }

}
