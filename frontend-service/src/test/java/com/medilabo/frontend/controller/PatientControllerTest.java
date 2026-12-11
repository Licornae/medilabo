package com.medilabo.frontend.controller;

import com.medilabo.frontend.config.SecurityConfig;
import com.medilabo.frontend.dto.AssessmentDto;
import com.medilabo.frontend.exception.RiskAssessmentException;
import com.medilabo.frontend.model.Note;
import com.medilabo.frontend.model.Patient;
import com.medilabo.frontend.service.AssessmentService;
import com.medilabo.frontend.service.NoteService;
import com.medilabo.frontend.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = PatientController.class,
        properties = {
                "app.security.username=test-user",
                "app.security.password=test-password"
        }
)
@Import(SecurityConfig.class)
@WithMockUser
public class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private NoteService noteService;

    @MockitoBean
    private AssessmentService assessmentService;

    @Test
    public void shouldDisplayPatientList() throws Exception {

        Patient patient = new Patient();
        patient.setId(1);
        patient.setFirstName("Test");
        patient.setLastName("TestNone");

        when(patientService.getAllPatients())
                .thenReturn(List.of(patient));

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(view().name("patients"))
                .andExpect(model().attributeExists("patients"));
    }

    @Test
    @WithMockUser
    public void shouldDisplayPatientDetails() throws Exception {

        Patient patient = new Patient();
        patient.setId(1);
        patient.setFirstName("Test");
        patient.setLastName("TestNone");

        Note note = new Note();
        note.setPatientId(1);
        note.setPatient("TestNone");
        note.setNote("Une note médicale");

        when(patientService.getPatientById(1))
                .thenReturn(patient);

        when(noteService.getNotesByPatientId(1))
                .thenReturn(List.of(note));

        when(assessmentService.getAssessmentByPatientId(1))
                .thenReturn(new AssessmentDto(1, "None"));

        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-detail"))
                .andExpect(model().attribute("patient", patient))
                .andExpect(model().attribute("notes", List.of(note)))
                .andExpect(content().string(containsString("Une note médicale"))
                );
    }

    @Test
    @WithMockUser
    public void shouldDisplayEditPatientForm() throws Exception {

        Patient patient = new Patient();
        patient.setId(1);
        patient.setFirstName("Test");
        patient.setLastName("TestNone");

        when(patientService.getPatientById(1))
                .thenReturn(patient);

        mockMvc.perform(get("/patients/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-edit"))
                .andExpect(model().attribute("patient", patient));
    }

    @Test
    @WithMockUser
    public void shouldUpdatePatient() throws Exception {

        Patient updatedPatient = new Patient();
        updatedPatient.setId(1);
        updatedPatient.setFirstName("Updated");
        updatedPatient.setLastName("TestNone");

        when(patientService.updatePatient(eq(1), any(Patient.class)))
                .thenReturn(updatedPatient);

        mockMvc.perform(post("/patients/1/edit")
                        .with(csrf())
                        .param("firstName", "Updated")
                        .param("lastName", "TestNone")
                        .param("birthDate", "1966-12-31")
                        .param("gender", "F")
                        .param("address", "New address")
                        .param("phoneNumber", "999-999-9999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients/1"));
    }

    @Test
    @WithMockUser
    public void shouldDisplayCreatePatientForm() throws Exception {

        mockMvc.perform(get("/patients/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-create"))
                .andExpect(model().attributeExists("patient"));
    }

    @Test
    @WithMockUser
    public void shouldCreatePatient() throws Exception {

        Patient createdPatient = new Patient();
        createdPatient.setId(5);
        createdPatient.setFirstName("New");
        createdPatient.setLastName("Patient");

        when(patientService.createPatient(any(Patient.class)))
                .thenReturn(createdPatient);

        mockMvc.perform(post("/patients/new")
                        .with(csrf())
                        .param("firstName", "New")
                        .param("lastName", "Patient")
                        .param("birthDate", "1990-01-01")
                        .param("gender", "M")
                        .param("address", "")
                        .param("phoneNumber", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients/5"));
    }

    @Test
    @WithMockUser
    public void shouldCreateNoteForPatient() throws Exception {

        Patient patient = new Patient();
        patient.setId(2);
        patient.setLastName("TestBorderline");

        when(patientService.getPatientById(2))
                .thenReturn(patient);

        mockMvc.perform(post("/patients/2/notes")
                        .with(csrf())
                        .param("note", "Nouvelle note médicale")
                        .param("patient", "NomFalsifie"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients/2"));

        verify(noteService).createNote(argThat(note -> note.getPatientId().equals(2)
                        && note.getPatient().equals("TestBorderline")
                        && note.getNote().equals("Nouvelle note médicale")
        ));
    }

    @Test
    @WithMockUser
    public void shouldDisplayRiskAssessmentOnPatientDetail() throws Exception {

        Patient patient = new Patient();
        patient.setId(3);
        patient.setFirstName("Test");
        patient.setLastName("TestLastName");
        patient.setBirthDate(LocalDate.of(2004, 6, 18));
        patient.setGender("M");
        patient.setAddress("Test address");
        patient.setPhoneNumber("0102030405");

        when(patientService.getPatientById(3)).thenReturn(patient);

        when(noteService.getNotesByPatientId(3)).thenReturn(List.of());

        when(assessmentService.getAssessmentByPatientId(3)).thenReturn(new AssessmentDto(3, "InDanger"));

        mockMvc.perform(get("/patients/3"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-detail"))
                .andExpect(model().attribute("patient", patient))
                .andExpect(model().attribute("risk", "InDanger"))
                .andExpect(content().string(containsString("Évaluation du risque de diabète")))
                .andExpect(content().string(containsString("InDanger")));

        verify(assessmentService).getAssessmentByPatientId(3);
    }

    @Test
    public void shouldDisplayPatientDetailWhenRiskAssessmentIsNotDefined()
            throws Exception {

        Patient patient = new Patient();
        patient.setId(3);
        patient.setFirstName("Test");
        patient.setLastName("TestInDanger");
        patient.setBirthDate(LocalDate.of(2004, 6, 18));
        patient.setGender("M");
        patient.setAddress("Test address");
        patient.setPhoneNumber("0102030405");

        when(patientService.getPatientById(3))
                .thenReturn(patient);

        when(noteService.getNotesByPatientId(3))
                .thenReturn(List.of());

        when(assessmentService.getAssessmentByPatientId(3))
                .thenThrow(RiskAssessmentException.notDefined(
                        new HttpClientErrorException(HttpStatus.valueOf(422))));

        mockMvc.perform(get("/patients/3"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-detail"))
                .andExpect(model().attribute("patient", patient))
                .andExpect(model().attribute("notes", List.of()))
                .andExpect(model().attributeDoesNotExist("risk"))
                .andExpect(model().attribute("riskError",
                        "L’évaluation des risques n’est pas définie pour ce patient."))
                .andExpect(content().string(containsString(
                        "L’évaluation des risques n’est pas définie pour ce patient."
                )));

        verify(assessmentService).getAssessmentByPatientId(3);
    }

    @Test
    public void shouldDisplayPatientDetailWhenAssessmentServiceIsUnavailable() throws Exception {

        Patient patient = new Patient();
        patient.setId(3);
        patient.setFirstName("Test");
        patient.setLastName("TestInDanger");
        patient.setBirthDate(LocalDate.of(2004, 6, 18));
        patient.setGender("M");
        patient.setAddress("Test address");
        patient.setPhoneNumber("0102030405");

        when(patientService.getPatientById(3)).thenReturn(patient);

        when(noteService.getNotesByPatientId(3)).thenReturn(List.of());

        when(assessmentService.getAssessmentByPatientId(3))
                .thenThrow(RiskAssessmentException.unavailable(
                        new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE)));

        mockMvc.perform(get("/patients/3"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-detail"))
                .andExpect(model().attribute("patient", patient))
                .andExpect(model().attribute("notes", List.of()))
                .andExpect(model().attributeDoesNotExist("risk"))
                .andExpect(model().attribute("riskError",
                        "L’évaluation des risques est temporairement indisponible."))
                .andExpect(content().string(containsString(
                        "L’évaluation des risques est temporairement indisponible."
                )));

        verify(assessmentService).getAssessmentByPatientId(3);
    }

    @Test
    public void shouldDisplayPatientDetailWhenAssessmentConnectionFails() throws Exception {

        Patient patient = new Patient();
        patient.setId(3);
        patient.setFirstName("Test");
        patient.setLastName("TestInDanger");
        patient.setBirthDate(LocalDate.of(2004, 6, 18));
        patient.setGender("M");
        patient.setAddress("Test address");
        patient.setPhoneNumber("0102030405");

        when(patientService.getPatientById(3)).thenReturn(patient);

        when(noteService.getNotesByPatientId(3)).thenReturn(List.of());

        when(assessmentService.getAssessmentByPatientId(3))
                .thenThrow(RiskAssessmentException.unavailable(
                        new ResourceAccessException("Connection refused")));

        mockMvc.perform(get("/patients/3"))
                .andExpect(status().isOk())
                .andExpect(view().name("patient-detail"))
                .andExpect(model().attribute("patient", patient))
                .andExpect(model().attribute("notes", List.of()))
                .andExpect(model().attributeDoesNotExist("risk"))
                .andExpect(model().attribute("riskError",
                        "L’évaluation des risques est temporairement indisponible."))
                .andExpect(content().string(containsString(
                        "L’évaluation des risques est temporairement indisponible."
                )));

        verify(assessmentService).getAssessmentByPatientId(3);
    }

    @Test
    public void shouldLogoutAuthenticatedUser() throws Exception {

        mockMvc.perform(post("/logout")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }

    @Test
    public void shouldRejectLogoutWithoutCsrfToken() throws Exception {

        mockMvc.perform(post("/logout"))
                .andExpect(status().isForbidden());
    }
}
