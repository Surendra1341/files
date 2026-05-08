package com.smartclinic.controller;

import com.smartclinic.model.Prescription;
import com.smartclinic.security.TokenService;
import com.smartclinic.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prescriptions")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final TokenService tokenService;

    /**
     * POST endpoint that saves a prescription with token and request body validation.
     * Returns structured success or error messages using ResponseEntity.
     */
    @PostMapping
    public ResponseEntity<?> savePrescription(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody Map<String, Object> request) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Authorization token is required"));
        }

        try {
            String token = authHeader.substring(7);
            if (tokenService.isTokenExpired(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Token has expired"));
            }

            String doctorEmail = tokenService.extractEmail(token);

            Long doctorId = Long.valueOf(request.get("doctorId").toString());
            Long patientId = Long.valueOf(request.get("patientId").toString());

            Prescription prescription = new Prescription();
            prescription.setMedicationName((String) request.get("medicationName"));
            prescription.setDosage((String) request.getOrDefault("dosage", ""));
            prescription.setFrequency((String) request.getOrDefault("frequency", ""));
            prescription.setDuration((String) request.getOrDefault("duration", ""));
            prescription.setInstructions((String) request.getOrDefault("instructions", ""));

            Prescription saved = prescriptionService.savePrescription(doctorId, patientId, prescription);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "success", true,
                            "message", "Prescription saved successfully",
                            "prescriptionId", saved.getId()
                    ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "success", false,
                            "message", "Failed to save prescription: " + e.getMessage()
                    ));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getPatientPrescriptions(
            @PathVariable Long patientId,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            if (tokenService.isTokenExpired(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Token expired"));
            }
            List<Prescription> prescriptions = prescriptionService.getPrescriptionsByPatient(patientId);
            return ResponseEntity.ok(Map.of("success", true, "prescriptions", prescriptions));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<?> getDoctorPrescriptions(
            @PathVariable Long doctorId,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            if (tokenService.isTokenExpired(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Token expired"));
            }
            List<Prescription> prescriptions = prescriptionService.getPrescriptionsByDoctor(doctorId);
            return ResponseEntity.ok(Map.of("success", true, "prescriptions", prescriptions));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
