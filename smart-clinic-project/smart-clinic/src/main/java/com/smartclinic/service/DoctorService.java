package com.smartclinic.service;

import com.smartclinic.model.Appointment;
import com.smartclinic.model.Doctor;
import com.smartclinic.repository.AppointmentRepository;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Returns available time slots for a doctor on a given date,
     * filtering out already-booked slots
     */
    public List<String> getAvailableTimeSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found with ID: " + doctorId));

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        List<Appointment> bookedAppointments = appointmentRepository
                .findByDoctorIdAndDate(doctorId, startOfDay, endOfDay);

        List<String> bookedTimes = bookedAppointments.stream()
                .map(a -> String.format("%02d:%02d", a.getAppointmentTime().getHour(),
                        a.getAppointmentTime().getMinute()))
                .collect(Collectors.toList());

        return doctor.getAvailableTimes().stream()
                .filter(time -> !bookedTimes.contains(time))
                .collect(Collectors.toList());
    }

    /**
     * Validates doctor login credentials and returns a structured response with JWT token
     */
    public Map<String, Object> login(String email, String password) {
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(email);

        if (doctorOpt.isEmpty()) {
            return Map.of("success", false, "message", "Doctor not found");
        }

        Doctor doctor = doctorOpt.get();

        if (!passwordEncoder.matches(password, doctor.getPassword())) {
            return Map.of("success", false, "message", "Invalid credentials");
        }

        String token = tokenService.generateToken(email, "DOCTOR");
        return Map.of(
                "success", true,
                "token", token,
                "doctorId", doctor.getId(),
                "name", doctor.getName(),
                "speciality", doctor.getSpeciality()
        );
    }

    public Doctor addDoctor(Doctor doctor) {
        doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));
        return doctorRepository.save(doctor);
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public List<Doctor> getDoctorsBySpeciality(String speciality) {
        return doctorRepository.findBySpeciality(speciality);
    }

    public List<Doctor> searchDoctorsByName(String name) {
        return doctorRepository.findByNameContainingIgnoreCase(name);
    }

    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }
}
