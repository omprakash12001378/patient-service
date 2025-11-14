package com.hcs.patientService.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcs.patientService.client.UserServiceClient;
import com.hcs.patientService.dto.*;
import com.hcs.patientService.entity.Patient;
import com.hcs.patientService.exception.ResourceNotFoundException;
import com.hcs.patientService.exception.DuplicateResourceException;
import com.hcs.patientService.repository.PatientRepository;
import com.hcs.patientService.service.PatientService;
import com.hcs.patientService.service.NotificationProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service Implementation for Patient operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final UserServiceClient userServiceClient;
    private final ModelMapper modelMapper;
    private final ObjectMapper objectMapper;
    private final NotificationProducerService notificationProducerService;

    @Override
    @Transactional
    public PatientResponseDto registerPatient(PatientRegistrationDto registrationDto) {
        log.info("Registering new patient");

        UUID userId = registrationDto.getUserId();

        // Create user if userId not provided
        if (userId == null) {
            log.info("Creating new user for patient: {}", registrationDto.getEmail());
            userId = createUserForPatient(registrationDto);
            registrationDto.setUserId(userId);
        } else {
            // Validate user exists
            validateUserExists(userId);
        }

        // Check if patient already exists for this user
        if (patientRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Patient already exists for user ID: " + userId);
        }

        // Check if email already exists
        if (patientRepository.existsByEmail(registrationDto.getEmail())) {
            throw new DuplicateResourceException("Patient with email " + registrationDto.getEmail() + " already exists");
        }

        // Create patient
        Patient patient = modelMapper.map(registrationDto, Patient.class);
        patient.setPatientNumber(generatePatientNumber());
        patient.setIsActive(true);

        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient registered successfully with ID: {}", savedPatient.getId());

        // Send notification
        try {
            Map<String, Object> notificationData = new HashMap<>();
            notificationData.put("patientNumber", savedPatient.getPatientNumber());
            notificationData.put("firstName", savedPatient.getFirstName());
            notificationData.put("lastName", savedPatient.getLastName());
            notificationData.put("email", savedPatient.getEmail());
            notificationData.put("bloodGroup", savedPatient.getBloodGroup() != null ? savedPatient.getBloodGroup().name() : "Not Specified");

            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .eventType("PATIENT_REGISTRATION")
                    .recipientEmail(savedPatient.getEmail())
                    .recipientName(savedPatient.getFirstName() + " " + savedPatient.getLastName())
                    .subject("Welcome to Healthcare Management System")
                    .templateName("patient-registration")
                    .data(notificationData)
                    .timestamp(LocalDateTime.now())
                    .build();

            notificationProducerService.sendNotification(notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send patient registration notification", e);
        }

        return mapToResponseDto(savedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDto getPatientById(UUID patientId) {
        log.info("Fetching patient by ID: {}", patientId);
        Patient patient = findPatientById(patientId);
        return mapToResponseDto(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDto getPatientByUserId(UUID userId) {
        log.info("Fetching patient by user ID: {}", userId);
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found for user ID: " + userId));
        return mapToResponseDto(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponseDto getPatientByPatientNumber(String patientNumber) {
        log.info("Fetching patient by patient number: {}", patientNumber);
        Patient patient = patientRepository.findByPatientNumber(patientNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with number: " + patientNumber));
        return mapToResponseDto(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDto> getAllPatients() {
        log.info("Fetching all patients");
        return patientRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDto> getAllActivePatients() {
        log.info("Fetching all active patients");
        return patientRepository.findByIsActive(true).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponseDto> searchPatients(String searchTerm) {
        log.info("Searching patients with term: {}", searchTerm);
        return patientRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(searchTerm, searchTerm)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PatientResponseDto updatePatient(UUID patientId, PatientUpdateDto updateDto) {
        log.info("Updating patient with ID: {}", patientId);
        Patient patient = findPatientById(patientId);

        // Update only non-null fields
        if (updateDto.getFirstName() != null) patient.setFirstName(updateDto.getFirstName());
        if (updateDto.getLastName() != null) patient.setLastName(updateDto.getLastName());
        if (updateDto.getEmail() != null) {
            if (!patient.getEmail().equals(updateDto.getEmail()) &&
                patientRepository.existsByEmail(updateDto.getEmail())) {
                throw new DuplicateResourceException("Email already exists: " + updateDto.getEmail());
            }
            patient.setEmail(updateDto.getEmail());
        }
        if (updateDto.getPhoneNumber() != null) patient.setPhoneNumber(updateDto.getPhoneNumber());
        if (updateDto.getDateOfBirth() != null) patient.setDateOfBirth(updateDto.getDateOfBirth());
        if (updateDto.getGender() != null) patient.setGender(updateDto.getGender());
        if (updateDto.getBloodGroup() != null) patient.setBloodGroup(updateDto.getBloodGroup());
        if (updateDto.getAddress() != null) patient.setAddress(updateDto.getAddress());
        if (updateDto.getCity() != null) patient.setCity(updateDto.getCity());
        if (updateDto.getState() != null) patient.setState(updateDto.getState());
        if (updateDto.getCountry() != null) patient.setCountry(updateDto.getCountry());
        if (updateDto.getPostalCode() != null) patient.setPostalCode(updateDto.getPostalCode());
        if (updateDto.getEmergencyContactName() != null) patient.setEmergencyContactName(updateDto.getEmergencyContactName());
        if (updateDto.getEmergencyContactPhone() != null) patient.setEmergencyContactPhone(updateDto.getEmergencyContactPhone());
        if (updateDto.getEmergencyContactRelation() != null) patient.setEmergencyContactRelation(updateDto.getEmergencyContactRelation());
        if (updateDto.getMedicalHistory() != null) patient.setMedicalHistory(updateDto.getMedicalHistory());
        if (updateDto.getAllergies() != null) patient.setAllergies(updateDto.getAllergies());
        if (updateDto.getCurrentMedications() != null) patient.setCurrentMedications(updateDto.getCurrentMedications());
        if (updateDto.getInsuranceProvider() != null) patient.setInsuranceProvider(updateDto.getInsuranceProvider());
        if (updateDto.getInsuranceNumber() != null) patient.setInsuranceNumber(updateDto.getInsuranceNumber());

        Patient updatedPatient = patientRepository.save(patient);
        log.info("Patient updated successfully: {}", patientId);

        return mapToResponseDto(updatedPatient);
    }

    @Override
    @Transactional
    public void activatePatient(UUID patientId) {
        log.info("Activating patient: {}", patientId);
        Patient patient = findPatientById(patientId);
        patient.setIsActive(true);
        patientRepository.save(patient);
        log.info("Patient activated successfully: {}", patientId);
    }

    @Override
    @Transactional
    public void deactivatePatient(UUID patientId) {
        log.info("Deactivating patient: {}", patientId);
        Patient patient = findPatientById(patientId);
        patient.setIsActive(false);
        patientRepository.save(patient);
        log.info("Patient deactivated successfully: {}", patientId);
    }

    @Override
    @Transactional
    public void deletePatient(UUID patientId) {
        log.info("Deleting patient: {}", patientId);
        Patient patient = findPatientById(patientId);
        patientRepository.delete(patient);
        log.info("Patient deleted successfully: {}", patientId);
    }

    // Helper methods

    private Patient findPatientById(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));
    }

    private UUID createUserForPatient(PatientRegistrationDto registrationDto) {
        try {
            // Create user registration request
            Map<String, Object> userRequest = new HashMap<>();
            userRequest.put("firstName", registrationDto.getFirstName());
            userRequest.put("lastName", registrationDto.getLastName());
            userRequest.put("username", registrationDto.getEmail().split("@")[0] + "_" + System.currentTimeMillis());
            userRequest.put("email", registrationDto.getEmail());
            userRequest.put("phoneNumber", registrationDto.getPhoneNumber());
            userRequest.put("password", "Patient@123"); // Default password
            userRequest.put("roles", Set.of("ROLE_PATIENT"));

            // Call user service to create user
            ResponseEntity<Map<String, Object>> response = userServiceClient.createUser(userRequest);
            Map<String, Object> responseBody = response.getBody();

            if (responseBody != null && responseBody.get("data") != null) {
                Map<String, Object> userData = (Map<String, Object>) responseBody.get("data");
                String userIdStr = (String) userData.get("id");
                return UUID.fromString(userIdStr);
            }

            throw new RuntimeException("Failed to create user account");
        } catch (Exception e) {
            log.error("Error creating user for patient: {}", e.getMessage());
            throw new RuntimeException("Failed to create user account: " + e.getMessage());
        }
    }

    private void validateUserExists(UUID userId) {
        try {
            userServiceClient.getUserById(userId);
        } catch (Exception e) {
            log.error("User not found with ID: {}", userId);
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
    }

    private PatientResponseDto mapToResponseDto(Patient patient) {
        PatientResponseDto dto = modelMapper.map(patient, PatientResponseDto.class);

        // Fetch user details via Feign Client
        try {
            var response = userServiceClient.getUserById(patient.getUserId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Object userData = responseBody.get("data");
                if (userData != null) {
                    UserDto userDto = objectMapper.convertValue(userData, UserDto.class);
                    dto.setUser(userDto);
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch user details for patient {}: {}", patient.getId(), e.getMessage());
            // Continue without user details
        }

        return dto;
    }

    private String generatePatientNumber() {
        String year = String.valueOf(Year.now().getValue());
        long count = patientRepository.count() + 1;
        return String.format("PAT-%s-%05d", year, count);
    }
}

