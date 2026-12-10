package com.medilabo.frontend.service;

import com.medilabo.frontend.client.AssessmentClient;
import com.medilabo.frontend.dto.AssessmentDto;
import com.medilabo.frontend.exception.RiskAssessmentException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Service
public class AssessmentService {

    private final AssessmentClient assessmentClient;

    public AssessmentService(AssessmentClient assessmentClient) {
        this.assessmentClient = assessmentClient;
    }

    public AssessmentDto getAssessmentByPatientId(Integer patientId){

        try {
            return assessmentClient.getAssessmentByPatientId(patientId);

        } catch (HttpClientErrorException exception) {

            if (exception.getStatusCode().value() == 422) {
                throw RiskAssessmentException.notDefined(exception);
            }

            throw exception;

        } catch (HttpServerErrorException | ResourceAccessException exception) {

            throw RiskAssessmentException.unavailable(exception);
        }
    }
}
