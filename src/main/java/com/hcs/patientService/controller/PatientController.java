package com.hcs.patientService.controller;

import com.hcs.patientService.dto.PatientRegistrationDto;
import com.hcs.patientService.dto.PatientResponseDto;
import com.hcs.patientService.dto.PatientUpdateDto;
import com.hcs.patientService.kafka.NotificationProducer;
import com.hcs.patientService.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Patient operations
 */
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Slf4j
public class PatientController {

    private final PatientService patientService;
    private final NotificationProducer notificationProducer;

    /**
     * Register a new patient
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerPatient(
            @Valid @RequestBody PatientRegistrationDto registrationDto) {
        log.info("Patient registration request received for user ID: {}", registrationDto.getUserId());

        PatientResponseDto patient = patientService.registerPatient(registrationDto);

        // Send notification event
        try {
            Map<String, Object> notificationEvent = new HashMap<>();
            notificationEvent.put("userId", patient.getUserId());
            notificationEvent.put("type", "PATIENT_REGISTRATION");
            notificationEvent.put("channel", "BOTH");
            notificationEvent.put("subject", "Patient Profile Created Successfully");
            notificationEvent.put("message", "Welcome to Healthcare Management System!");
            notificationEvent.put("recipientEmail", patient.getEmail());
            notificationEvent.put("recipientName", patient.getFirstName() + " " + patient.getLastName());
            notificationEvent.put("templateData", Map.of(
                "patientId", patient.getId().toString(),
                "email", patient.getEmail(),
                "contactNumber", patient.getPhoneNumber() != null ? patient.getPhoneNumber() : "",
                "bloodGroup", patient.getBloodGroup() != null ? patient.getBloodGroup() : "Not specified"
            ));

            notificationProducer.sendNotification("patient-registration", notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send patient registration notification", e);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Patient registered successfully");
        response.put("data", patient);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get patient by ID
     */
    @GetMapping("/{patientId}")
    public ResponseEntity<Map<String, Object>> getPatientById(@PathVariable UUID patientId) {
        log.info("Get patient by ID request: {}", patientId);

        PatientResponseDto patient = patientService.getPatientById(patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", patient);

        return ResponseEntity.ok(response);
    }

    /**
     * Get patient by user ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getPatientByUserId(@PathVariable UUID userId) {
        log.info("Get patient by user ID request: {}", userId);

        PatientResponseDto patient = patientService.getPatientByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", patient);

        return ResponseEntity.ok(response);
    }

    /**
     * Get patient by patient number
     */
    @GetMapping("/number/{patientNumber}")
    public ResponseEntity<Map<String, Object>> getPatientByPatientNumber(@PathVariable String patientNumber) {
        log.info("Get patient by patient number request: {}", patientNumber);

        PatientResponseDto patient = patientService.getPatientByPatientNumber(patientNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", patient);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all patients
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPatients() {
        log.info("Get all patients request");

        List<PatientResponseDto> patients = patientService.getAllPatients();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", patients);
        response.put("count", patients.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get all active patients
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getAllActivePatients() {
        log.info("Get all active patients request");

        List<PatientResponseDto> patients = patientService.getAllActivePatients();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", patients);
        response.put("count", patients.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Search patients
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchPatients(@RequestParam String query) {
        log.info("Search patients request with query: {}", query);

        List<PatientResponseDto> patients = patientService.searchPatients(query);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", patients);
        response.put("count", patients.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Update patient
     */
    @PutMapping("/{patientId}")
    public ResponseEntity<Map<String, Object>> updatePatient(
            @PathVariable UUID patientId,
            @Valid @RequestBody PatientUpdateDto updateDto) {
        log.info("Update patient request for ID: {}", patientId);

        PatientResponseDto patient = patientService.updatePatient(patientId, updateDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Patient updated successfully");
        response.put("data", patient);

        return ResponseEntity.ok(response);
    }

    /**
     * Activate patient
     */
    @PatchMapping("/{patientId}/activate")
    public ResponseEntity<Map<String, Object>> activatePatient(@PathVariable UUID patientId) {
        log.info("Activate patient request for ID: {}", patientId);

        patientService.activatePatient(patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Patient activated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate patient
     */
    @PatchMapping("/{patientId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivatePatient(@PathVariable UUID patientId) {
        log.info("Deactivate patient request for ID: {}", patientId);

        patientService.deactivatePatient(patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Patient deactivated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Delete patient
     */
    @DeleteMapping("/{patientId}")
    public ResponseEntity<Map<String, Object>> deletePatient(@PathVariable UUID patientId) {
        log.info("Delete patient request for ID: {}", patientId);

        patientService.deletePatient(patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Patient deleted successfully");

        return ResponseEntity.ok(response);
    }
}

