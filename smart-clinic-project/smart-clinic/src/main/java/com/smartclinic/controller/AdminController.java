package com.smartclinic.controller;

import com.smartclinic.model.Admin;
import com.smartclinic.model.Doctor;
import com.smartclinic.repository.AdminRepository;
import com.smartclinic.security.TokenService;
import com.smartclinic.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminController {

    private final AdminRepository adminRepository;
    private final DoctorService doctorService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        return adminRepository.findByEmail(email).map(admin -> {
            if (passwordEncoder.matches(password, admin.getPassword())) {
                String token = tokenService.generateToken(email, "ADMIN");
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "token", token,
                        "adminId", admin.getId(),
                        "name", admin.getName()
                ));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.<String, Object>of("success", false, "message", "Invalid credentials"));
        }).orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "Admin not found")));
    }

    @PostMapping("/doctors")
    public ResponseEntity<?> addDoctor(
            @RequestBody Doctor doctor,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            if (tokenService.isTokenExpired(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Token expired"));
            }
            Doctor saved = doctorService.addDoctor(doctor);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("success", true, "message", "Doctor added", "doctorId", saved.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
