package com.medilabo.assessment.controller;

import com.medilabo.assessment.exception.GlobalExceptionHandler;
import com.medilabo.assessment.exception.PatientNotFoundException;
import com.medilabo.assessment.exception.RiskAssessmentNotDefinedException;
import com.medilabo.assessment.service.AssessmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AssessmentControllerTest {

    private MockMvc mockMvc;
    private AssessmentService assessmentService;

    @BeforeEach
    public void setUp() {

        assessmentService = mock(AssessmentService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new AssessmentController(assessmentService)
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    public void shouldReturnRiskAssessmentByPatientId() throws Exception {

        when(assessmentService.assessByPatientId(3))
                .thenReturn("InDanger");

        mockMvc.perform(get("/assessments/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientId").value(3))
                .andExpect(jsonPath("$.risk").value("InDanger"));

        verify(assessmentService).assessByPatientId(3);
    }

    @Test
    public void shouldReturn422WhenRiskAssessmentIsNotDefined() throws Exception {

        when(assessmentService.assessByPatientId(3))
                .thenThrow(new RiskAssessmentNotDefinedException());

        mockMvc.perform(get("/assessments/3"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.message").value(
                        "L’évaluation des risques n’est pas définie pour ce patient."
                ));

        verify(assessmentService).assessByPatientId(3);
    }

    @Test
    public void shouldReturn404WhenPatientNotFound() throws Exception {

        when(assessmentService.assessByPatientId(999))
                .thenThrow(new PatientNotFoundException(
                        new HttpClientErrorException(HttpStatus.NOT_FOUND)
                ));

        mockMvc.perform(get("/assessments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "Patient introuvable."
                ));

        verify(assessmentService).assessByPatientId(999);
    }

    @Test
    public void shouldReturn503WhenRequiredServiceIsUnavailable() throws Exception {

        when(assessmentService.assessByPatientId(1))
                .thenThrow(new HttpServerErrorException(
                        HttpStatus.SERVICE_UNAVAILABLE
                ));

        mockMvc.perform(get("/assessments/1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "Le service d’évaluation des risques est temporairement indisponible."
                ));

        verify(assessmentService).assessByPatientId(1);
    }

    @Test
    public void shouldReturn503WhenConnectionFails() throws Exception {

        when(assessmentService.assessByPatientId(1))
                .thenThrow(new ResourceAccessException(
                        "Connection refused"
                ));

        mockMvc.perform(get("/assessments/1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "Le service d’évaluation des risques est temporairement indisponible."
                ));

        verify(assessmentService).assessByPatientId(1);
    }

    @Test
    public void shouldReturn502WhenUpstreamAuthenticationFails() throws Exception {

        when(assessmentService.assessByPatientId(1))
                .thenThrow(new HttpClientErrorException(
                        HttpStatus.UNAUTHORIZED
                ));

        mockMvc.perform(get("/assessments/1"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value(
                        "Impossible de récupérer les données nécessaires à l’évaluation."
                ));

        verify(assessmentService).assessByPatientId(1);
    }
}