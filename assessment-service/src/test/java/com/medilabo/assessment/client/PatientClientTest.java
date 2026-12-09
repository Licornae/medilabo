package com.medilabo.assessment.client;

import com.medilabo.assessment.config.RestClientConfig;
import com.medilabo.assessment.dto.PatientDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class PatientClientTest {

    private MockRestServiceServer mockServer;
    private PatientClient patientClient;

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

        patientClient = new PatientClient(builder.build());
    }

    @Test
    public void shouldGetPatientById() {

        mockServer.expect(requestTo("http://localhost:8081/patients/1"))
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
                            "id": 1,
                            "firstName": "Test",
                            "lastName": "TestNone",
                            "birthDate": "1966-12-31",
                            "gender": "F"
                        }
                        """, MediaType.APPLICATION_JSON));

        PatientDto result = patientClient.getPatientById(1);

        assertThat(result).isNotNull();
        assertThat(result.birthDate())
                .isEqualTo(LocalDate.of(1966, 12, 31));
        assertThat(result.gender()).isEqualTo("F");

        mockServer.verify();
    }

    @Test
    public void shouldThrowExceptionWhenPatientNotFound() {

        mockServer.expect(requestTo("http://localhost:8081/patients/999"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> patientClient.getPatientById(999))
                .isInstanceOf(HttpClientErrorException.NotFound.class);

        mockServer.verify();
    }

    @Test
    public void shouldThrowExceptionWhenPatientServiceIsUnavailable() {

        mockServer.expect(requestTo("http://localhost:8081/patients/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThatThrownBy(() -> patientClient.getPatientById(1))
                .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);

        mockServer.verify();
    }
}