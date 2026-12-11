package com.medilabo.assessment.service;

import com.medilabo.assessment.client.NoteClient;
import com.medilabo.assessment.client.PatientClient;
import com.medilabo.assessment.dto.NoteDto;
import com.medilabo.assessment.dto.PatientDto;
import com.medilabo.assessment.exception.PatientNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.*;

public class AssessmentServiceTest {

    private PatientClient patientClient;
    private NoteClient noteClient;
    private RiskAssessmentService riskAssessmentService;
    private AssessmentService assessmentService;

    @BeforeEach
    public void setUp() {

        patientClient = mock(PatientClient.class);
        noteClient = mock(NoteClient.class);
        riskAssessmentService = mock(RiskAssessmentService.class);

        //Pour que le test reste valable au cours du temps
        Clock clock = Clock.fixed(Instant.parse("2026-06-17T12:00:00Z"), ZoneOffset.UTC);

        assessmentService = new AssessmentService(
                patientClient,
                noteClient,
                riskAssessmentService,
                clock
        );
    }

    @Test
    public void shouldAssessRiskByPatientId() {

        PatientDto patient = new PatientDto(
                LocalDate.of(2004, 6, 18),
                "M"
        );

        List<NoteDto> notes = List.of(
                new NoteDto("Fumeur"),
                new NoteDto("Anormal"),
                new NoteDto("Cholestérol")
        );

        when(patientClient.getPatientById(3)).thenReturn(patient);
        when(noteClient.getNotesByPatientId(3)).thenReturn(notes);
        when(riskAssessmentService.assess(List.of("Fumeur", "Anormal", "Cholestérol"), 21, "M")).thenReturn("InDanger");

        String result = assessmentService.assessByPatientId(3);

        assertThat(result).isEqualTo("InDanger");

        verify(patientClient).getPatientById(3);
        verify(noteClient).getNotesByPatientId(3);
        verify(riskAssessmentService).assess(List.of("Fumeur", "Anormal", "Cholestérol"), 21, "M");
    }

    @Test
    public void shouldAssessRiskWhenPatientHasNoNotes() {

        PatientDto patient = new PatientDto(LocalDate.of(1980, 1, 1), "F");

        when(patientClient.getPatientById(1)).thenReturn(patient);

        when(noteClient.getNotesByPatientId(1)).thenReturn(List.of());

        when(riskAssessmentService.assess(List.of(), 46, "F")).thenReturn("None");

        String result = assessmentService.assessByPatientId(1);

        assertThat(result).isEqualTo("None");

        verify(patientClient).getPatientById(1);
        verify(noteClient).getNotesByPatientId(1);

        verify(riskAssessmentService).assess(List.of(), 46, "F");
    }

    @Test
    public void shouldThrowExceptionWhenPatientNotFound() {

        when(patientClient.getPatientById(999))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> assessmentService.assessByPatientId(999))
                .isInstanceOf(PatientNotFoundException.class);

        verify(patientClient).getPatientById(999);

        verifyNoInteractions(noteClient, riskAssessmentService);
    }

    @Test
    public void shouldThrowExceptionWhenNoteServiceIsUnavailable() {

        PatientDto patient = new PatientDto(LocalDate.of(1980, 1, 1), "F");

        when(patientClient.getPatientById(1)).thenReturn(patient);

        when(noteClient.getNotesByPatientId(1))
                .thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE));

        assertThatThrownBy(() -> assessmentService.assessByPatientId(1))
                .isInstanceOf(HttpServerErrorException.class);

        verify(patientClient).getPatientById(1);
        verify(noteClient).getNotesByPatientId(1);

        verifyNoInteractions(riskAssessmentService);
    }

    @ParameterizedTest
    @CsvSource({
            "1996-06-18, 29",
            "1996-06-17, 30",
            "1996-06-16, 30"
    })
    public void shouldCalculateAgeCorrectlyAroundThirtiethBirthday(
            String birthDate, int expectedAge) {

        PatientDto patient = new PatientDto(
                LocalDate.parse(birthDate),
                "M"
        );

        List<NoteDto> notes = List.of(
                new NoteDto("Poids"),
                new NoteDto("Anormal"),
                new NoteDto("Cholestérol")
        );

        when(patientClient.getPatientById(1)).thenReturn(patient);

        when(noteClient.getNotesByPatientId(1)).thenReturn(notes);

        assessmentService.assessByPatientId(1);

        verify(riskAssessmentService).assess(List.of("Poids", "Anormal", "Cholestérol"), expectedAge, "M");
    }
}