package com.medilabo.assessment.config;

import com.medilabo.assessment.service.AssessmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "gateway.security.username=test-user",
        "gateway.security.password=test-password",
        "app.security.username=test-user",
        "app.security.password=test-password"
})
@AutoConfigureMockMvc
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssessmentService assessmentService;

    @Test
    public void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/assessments/3"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(assessmentService);
    }

    @Test
    public void shouldRejectInvalidCredentials() throws Exception {

        mockMvc.perform(get("/assessments/3")
                .header("Authorization", "Basic " +
                        HttpHeaders.encodeBasicAuth(
                                "test-user",
                                "wrong-password",
                                StandardCharsets.ISO_8859_1
                        )))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(assessmentService);
    }

    @Test
    public void shouldAllowAuthenticatedRequest() throws Exception {

        when(assessmentService.assessByPatientId(3))
                .thenReturn("InDanger");

        mockMvc.perform(get("/assessments/3")
                        .header("Authorization", "Basic " +
                                HttpHeaders.encodeBasicAuth(
                                        "test-user",
                                        "test-password",
                                        StandardCharsets.ISO_8859_1
                                )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientId").value(3))
                .andExpect(jsonPath("$.risk").value("InDanger"));

        verify(assessmentService).assessByPatientId(3);
    }
}