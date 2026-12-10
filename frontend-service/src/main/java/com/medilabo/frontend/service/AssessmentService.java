package com.medilabo.frontend.service;

import com.medilabo.frontend.client.AssessmentClient;
import com.medilabo.frontend.dto.AssessmentDto;
import org.springframework.stereotype.Service;

@Service
public class AssessmentService {

    private final AssessmentClient assessmentClient;

    public AssessmentService(AssessmentClient assessmentClient) {
        this.assessmentClient = assessmentClient;
    }

    public AssessmentDto getAssessmentByPatientId(Integer patientId){
        return assessmentClient.getAssessmentByPatientId(patientId);
    }
}
