package com.hcs.patientService.service;

import com.hcs.patientService.dto.PatientRegistrationDto;
import com.hcs.patientService.dto.PatientResponseDto;
import com.hcs.patientService.dto.PatientUpdateDto;

import java.util.List;
import java.util.UUID;

/**
 * Service Interface for Patient operations
 */
public interface PatientService {

    PatientResponseDto registerPatient(PatientRegistrationDto registrationDto);

    PatientResponseDto getPatientById(UUID patientId);

    PatientResponseDto getPatientByUserId(UUID userId);

    PatientResponseDto getPatientByPatientNumber(String patientNumber);

    List<PatientResponseDto> getAllPatients();

    List<PatientResponseDto> getAllActivePatients();

    List<PatientResponseDto> searchPatients(String searchTerm);

    PatientResponseDto updatePatient(UUID patientId, PatientUpdateDto updateDto);

    void activatePatient(UUID patientId);

    void deactivatePatient(UUID patientId);

    void deletePatient(UUID patientId);
}

