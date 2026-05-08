package com.smartclinic.repository;

import com.smartclinic.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Retrieve patient by email using derived query
     */
    Optional<Patient> findByEmail(String email);

    /**
     * Retrieve patient using either email or phone number
     */
    @Query("SELECT p FROM Patient p WHERE p.email = :identifier OR p.phoneNumber = :identifier")
    Optional<Patient> findByEmailOrPhone(@Param("identifier") String identifier);

    boolean existsByEmail(String email);
}
