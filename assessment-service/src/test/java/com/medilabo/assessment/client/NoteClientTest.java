package com.medilabo.assessment.client;

import com.medilabo.assessment.config.RestClientConfig;
import com.medilabo.assessment.dto.NoteDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class NoteClientTest {

    private MockRestServiceServer mockServer;
    private NoteClient noteClient;

    @BeforeEach
    public void setUp() {

        RestClient.Builder builder = new RestClientConfig()
                .restClient("http://localhost:8081",
                        "test-user",
                        "test-password")
                .mutate();

        mockServer = MockRestServiceServer.bindTo(builder).build();

        noteClient = new NoteClient(builder.build());
    }

    @Test
    public void shouldGetNotesByPatientId() {

        mockServer.expect(requestTo(
                        "http://localhost:8081/notes/patient/1"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION,
                        "Basic " + HttpHeaders.encodeBasicAuth(
                                "test-user",
                                "test-password",
                                StandardCharsets.ISO_8859_1)))
                .andRespond(withSuccess("""
                        [
                            {
                                "id": "1",
                                "patientId": 1,
                                "patient": "TestNone",
                                "note": "Le patient se sent très bien"
                            },
                            {
                                "id": "2",
                                "patientId": 1,
                                "patient": "TestNone",
                                "note": "Poids normal"
                            }
                        ]
                        """, MediaType.APPLICATION_JSON));

        List<NoteDto> result = noteClient.getNotesByPatientId(1);

        assertThat(result).hasSize(2);

        assertThat(result.get(0).note()).isEqualTo("Le patient se sent très bien");

        assertThat(result.get(1).note()).isEqualTo("Poids normal");

        mockServer.verify();
    }

    @Test
    public void shouldReturnEmptyListWhenPatientHasNoNotes() {

        mockServer.expect(requestTo(
                        "http://localhost:8081/notes/patient/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        List<NoteDto> result = noteClient.getNotesByPatientId(1);

        assertThat(result).isNotNull().isEmpty();

        mockServer.verify();
    }

    @Test
    public void shouldThrowExceptionWhenNotesEndpointNotFound() {

        mockServer.expect(requestTo(
                        "http://localhost:8081/notes/patient/999"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> noteClient.getNotesByPatientId(999))
                .isInstanceOf(HttpClientErrorException.NotFound.class);

        mockServer.verify();
    }

    @Test
    public void shouldThrowExceptionWhenNoteServiceIsUnavailable() {

        mockServer.expect(requestTo(
                        "http://localhost:8081/notes/patient/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThatThrownBy(() -> noteClient.getNotesByPatientId(1))
                .isInstanceOf(HttpServerErrorException.ServiceUnavailable.class);

        mockServer.verify();
    }
}