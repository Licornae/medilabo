package com.medilabo.frontend.client;

import com.medilabo.frontend.config.RestClientConfig;
import com.medilabo.frontend.dto.AssessmentDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class AssessmentClientTest {

    private MockRestServiceServer mockServer;
    private AssessmentClient assessmentClient;

    @BeforeEach
    public void setUp() {

        RestClient.Builder builder = new RestClientConfig()
                .restClient(
                        "http://localhost:8081",
                        "test-user",
                        "test-password"
                )
                .mutate();

        mockServer = MockRestServiceServer.bindTo(builder).build();

        assessmentClient = new AssessmentClient(builder.build());
    }

    @Test
    public void shouldGetAssessmentByPatientId() {

        mockServer.expect(requestTo(
                        "http://localhost:8081/assessments/3"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        HttpHeaders.AUTHORIZATION,
                        "Basic " + HttpHeaders.encodeBasicAuth(
                                "test-user",
                                "test-password",
                                StandardCharsets.ISO_8859_1
                        )
                ))
                .andRespond(withSuccess("""
                        {
                            "patientId": 3,
                            "risk": "InDanger"
                        }
                        """, MediaType.APPLICATION_JSON));

        AssessmentDto result = assessmentClient.getAssessmentByPatientId(3);

        assertThat(result).isNotNull();
        assertThat(result.patientId()).isEqualTo(3);
        assertThat(result.risk()).isEqualTo("InDanger");

        mockServer.verify();
    }
}