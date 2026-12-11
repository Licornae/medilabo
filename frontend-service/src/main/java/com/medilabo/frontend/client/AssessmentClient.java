package com.medilabo.frontend.client;

import com.medilabo.frontend.dto.AssessmentDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AssessmentClient {

    private final RestClient restClient;

    public AssessmentClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public AssessmentDto getAssessmentByPatientId(Integer patientId){

        return restClient.get()
                .uri("/assessments/{patientId}", patientId)
                .retrieve()
                .body(AssessmentDto.class);
    }
}
