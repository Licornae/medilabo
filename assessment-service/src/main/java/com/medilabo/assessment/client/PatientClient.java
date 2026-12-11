package com.medilabo.assessment.client;

import com.medilabo.assessment.dto.PatientDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PatientClient {

    private final RestClient restClient;

    public PatientClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public PatientDto getPatientById(Integer patientId) {

        return restClient.get()
                .uri("/patients/{id}", patientId)
                .retrieve()
                .body(PatientDto.class);
    }
}