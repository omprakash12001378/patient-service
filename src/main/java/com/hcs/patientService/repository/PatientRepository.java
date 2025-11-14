package com.hcs.patientService.repository;

import com.hcs.patientService.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Patient Entity
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByUserId(UUID userId);

    Optional<Patient> findByPatientNumber(String patientNumber);

    Optional<Patient> findByEmail(String email);

    List<Patient> findByIsActive(Boolean isActive);

    List<Patient> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);

    boolean existsByUserId(UUID userId);

    boolean existsByEmail(String email);

    boolean existsByPatientNumber(String patientNumber);
}

