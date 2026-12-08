package com.medilabo.assessment.dto;


import java.time.LocalDate;

public record PatientDto(
        LocalDate birthDate,
        String gender) {}
