package com.medilabo.frontend.controller;

import com.medilabo.frontend.dto.AssessmentDto;
import com.medilabo.frontend.model.Note;
import com.medilabo.frontend.model.Patient;
import com.medilabo.frontend.service.AssessmentService;
import com.medilabo.frontend.service.NoteService;
import com.medilabo.frontend.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Controller
public class PatientController {

    private final NoteService noteService;
    private final PatientService patientService;
    private final AssessmentService assessmentService;

    public PatientController(NoteService noteService, PatientService patientService, AssessmentService assessmentService) {
        this.noteService = noteService;
        this.patientService = patientService;
        this.assessmentService = assessmentService;
    }

    @GetMapping("/patients")
    public String getPatients(Model model) {

        model.addAttribute("patients", patientService.getAllPatients());

        return "patients";
    }

    @GetMapping("/patients/{id}")
    public String getPatientById(@PathVariable Integer id, Model model) {

        model.addAttribute("patient", patientService.getPatientById(id));
        model.addAttribute("notes", noteService.getNotesByPatientId(id));

        try {
            AssessmentDto assessment = assessmentService.getAssessmentByPatientId(id);

            model.addAttribute("risk", assessment.risk());

        } catch (HttpClientErrorException exception) {

            if (exception.getStatusCode().value() == 422) {

                model.addAttribute("riskError", "L’évaluation des risques n’est pas définie pour ce patient.");

            } else {
                throw exception;
            }
        } catch (HttpServerErrorException | ResourceAccessException exception) {

            model.addAttribute("riskError","L’évaluation des risques est temporairement indisponible.");
        }
        return "patient-detail";
    }

    @GetMapping("/patients/{id}/edit")
    public String showEditForm(
            @PathVariable Integer id,
            Model model) {

        model.addAttribute("patient", patientService.getPatientById(id));

        return "patient-edit";
    }

    @PostMapping("/patients/{id}/edit")
    public String updatePatient(
            @PathVariable Integer id,
            @ModelAttribute Patient patient) {

        patientService.updatePatient(id, patient);

        return "redirect:/patients/" + id;
    }

    @GetMapping("/patients/new")
    public String showCreateForm(Model model) {

        model.addAttribute("patient", new Patient());

        return "patient-create";
    }

    @PostMapping("/patients/new")
    public String createPatient(@ModelAttribute Patient patient) {

        Patient createdPatient = patientService.createPatient(patient);

        return "redirect:/patients/" + createdPatient.getId();
    }

    @PostMapping("/patients/{id}/notes")
    public String createNoteForPatient(@PathVariable Integer id, @RequestParam String note) {

        Patient patient = patientService.getPatientById(id);

        Note newNote = new Note();
        newNote.setPatientId(id);
        newNote.setPatient(patient.getLastName());
        newNote.setNote(note);

        noteService.createNote(newNote);

        return "redirect:/patients/" + id;
    }


}
