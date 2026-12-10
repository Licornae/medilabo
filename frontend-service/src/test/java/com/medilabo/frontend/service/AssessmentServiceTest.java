package com.medilabo.frontend.service;

import com.medilabo.frontend.client.AssessmentClient;
import com.medilabo.frontend.dto.AssessmentDto;
import com.medilabo.frontend.exception.RiskAssessmentException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class AssessmentServiceTest {

    private AssessmentClient assessmentClient;
    private AssessmentService assessmentService;

    @BeforeEach
    public void setUp() {

        assessmentClient = mock(AssessmentClient.class);

        assessmentService = new AssessmentService(assessmentClient);
    }

    @Test
    public void shouldGetAssessmentByPatientId() {

        AssessmentDto expectedAssessment =
                new AssessmentDto(3, "InDanger");

        when(assessmentClient.getAssessmentByPatientId(3)).thenReturn(expectedAssessment);

        AssessmentDto result = assessmentService.getAssessmentByPatientId(3);

        assertThat(result).isEqualTo(expectedAssessment);

        verify(assessmentClient).getAssessmentByPatientId(3);
    }

    @Test
    public void shouldThrowRiskAssessmentExceptionWhenRiskIsNotDefined() {

        HttpClientErrorException exception = new HttpClientErrorException(HttpStatus.valueOf(422));

        when(assessmentClient.getAssessmentByPatientId(3)).thenThrow(exception);

        assertThatThrownBy(() ->
                assessmentService.getAssessmentByPatientId(3))
                .isInstanceOf(RiskAssessmentException.class)
                .hasMessage("L’évaluation des risques n’est pas définie pour ce patient.")
                .hasCause(exception);
    }

    @Test
    public void shouldThrowRiskAssessmentExceptionWhenServiceIsUnavailable() {

        HttpServerErrorException exception = new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE);

        when(assessmentClient.getAssessmentByPatientId(3)).thenThrow(exception);

        assertThatThrownBy(() ->
                assessmentService.getAssessmentByPatientId(3))
                .isInstanceOf(RiskAssessmentException.class)
                .hasMessage("L’évaluation des risques est temporairement indisponible.")
                .hasCause(exception);
    }

    @Test
    public void shouldThrowRiskAssessmentExceptionWhenConnectionFails() {

        ResourceAccessException exception = new ResourceAccessException("Connection refused");

        when(assessmentClient.getAssessmentByPatientId(3)).thenThrow(exception);

        assertThatThrownBy(() ->
                assessmentService.getAssessmentByPatientId(3))
                .isInstanceOf(RiskAssessmentException.class)
                .hasMessage("L’évaluation des risques est temporairement indisponible.")
                .hasCause(exception);
    }
}