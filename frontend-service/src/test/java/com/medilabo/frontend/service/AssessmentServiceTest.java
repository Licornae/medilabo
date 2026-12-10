package com.medilabo.frontend.service;

import com.medilabo.frontend.client.AssessmentClient;
import com.medilabo.frontend.dto.AssessmentDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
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
}