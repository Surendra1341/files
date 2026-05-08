package com.smartclinic.repository;

import com.smartclinic.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByEmail(String email);

    List<Doctor> findBySpeciality(String speciality);

    List<Doctor> findByNameContainingIgnoreCase(String name);

    @Query("SELECT d FROM Doctor d WHERE d.speciality = :speciality AND d.isActive = true")
    List<Doctor> findActiveBySpeciality(@Param("speciality") String speciality);

    boolean existsByEmail(String email);
}
