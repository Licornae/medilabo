package com.medilabo.assessment.service;

import com.medilabo.assessment.client.NoteClient;
import com.medilabo.assessment.client.PatientClient;
import com.medilabo.assessment.dto.NoteDto;
import com.medilabo.assessment.dto.PatientDto;
import com.medilabo.assessment.exception.PatientNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class AssessmentService {

    private final PatientClient patientClient;
    private final NoteClient noteClient;
    private final RiskAssessmentService riskAssessmentService;
    private final Clock clock;

    public AssessmentService(
            PatientClient patientClient,
            NoteClient noteClient,
            RiskAssessmentService riskAssessmentService,
            Clock clock) {

        this.patientClient = patientClient;
        this.noteClient = noteClient;
        this.riskAssessmentService = riskAssessmentService;
        this.clock = clock;
    }

    public String assessByPatientId(Integer patientId) {

        PatientDto patient;

        try {
            patient = patientClient.getPatientById(patientId);
        } catch (HttpClientErrorException exception) {
            if (exception.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                throw new PatientNotFoundException(exception);
            }

            throw exception;
        }

        List<NoteDto> notes = noteClient.getNotesByPatientId(patientId);

        int age = Period.between(
                patient.birthDate(),
                LocalDate.now(clock)).getYears();

        List<String> noteContents = notes.stream()
                .map(NoteDto::note)
                .toList();

        return riskAssessmentService.assess(noteContents, age, patient.gender());
    }
}