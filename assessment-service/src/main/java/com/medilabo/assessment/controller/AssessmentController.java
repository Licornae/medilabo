package com.medilabo.assessment.controller;

import com.medilabo.assessment.dto.AssessmentDto;
import com.medilabo.assessment.service.AssessmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping("/{patientId}")
    public AssessmentDto getAssessmentByPatientId(
            @PathVariable Integer patientId) {

        String risk = assessmentService.assessByPatientId(patientId);

        return new AssessmentDto(patientId, risk);
    }
}
