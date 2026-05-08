package com.smartclinic.service;

import com.smartclinic.model.Patient;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public Patient registerPatient(Patient patient) {
        patient.setPassword(passwordEncoder.encode(patient.getPassword()));
        return patientRepository.save(patient);
    }

    public Map<String, Object> login(String email, String password) {
        Optional<Patient> patientOpt = patientRepository.findByEmail(email);

        if (patientOpt.isEmpty()) {
            return Map.of("success", false, "message", "Patient not found");
        }

        Patient patient = patientOpt.get();

        if (!passwordEncoder.matches(password, patient.getPassword())) {
            return Map.of("success", false, "message", "Invalid credentials");
        }

        String token = tokenService.generateToken(email, "PATIENT");
        return Map.of(
                "success", true,
                "token", token,
                "patientId", patient.getId(),
                "name", patient.getName()
        );
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    public Optional<Patient> getPatientByEmail(String email) {
        return patientRepository.findByEmail(email);
    }
}
