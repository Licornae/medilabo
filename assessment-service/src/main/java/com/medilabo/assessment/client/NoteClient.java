package com.medilabo.assessment.client;

import com.medilabo.assessment.dto.NoteDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class NoteClient {

    private final RestClient restClient;

    public NoteClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<NoteDto> getNotesByPatientId(Integer patientId) {

        return restClient.get()
                .uri("/notes/patient/{patientId}", patientId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<NoteDto>>() {});
    }
}