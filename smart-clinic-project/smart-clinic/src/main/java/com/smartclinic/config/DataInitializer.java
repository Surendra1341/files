package com.smartclinic.config;

import com.smartclinic.model.Admin;
import com.smartclinic.model.Appointment;
import com.smartclinic.model.Doctor;
import com.smartclinic.model.Patient;
import com.smartclinic.repository.AdminRepository;
import com.smartclinic.repository.AppointmentRepository;
import com.smartclinic.repository.DoctorRepository;
import com.smartclinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Seed Admin
        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setName("Super Admin");
            admin.setEmail("admin@smartclinic.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            adminRepository.save(admin);
            System.out.println("Admin seeded: admin@smartclinic.com / admin123");
        }

        // Seed Doctors
        if (doctorRepository.count() == 0) {
            List<Doctor> doctors = Arrays.asList(
                createDoctor("Dr. Sarah Johnson", "sarah@smartclinic.com", "pass123", "Cardiology", "555-0101", "LIC001",
                    Arrays.asList("09:00", "10:00", "11:00", "14:00", "15:00", "16:00")),
                createDoctor("Dr. Michael Chen", "mchen@smartclinic.com", "pass123", "Neurology", "555-0102", "LIC002",
                    Arrays.asList("08:00", "09:00", "10:00", "13:00", "14:00")),
                createDoctor("Dr. Priya Patel", "ppatel@smartclinic.com", "pass123", "Pediatrics", "555-0103", "LIC003",
                    Arrays.asList("10:00", "11:00", "12:00", "15:00", "16:00", "17:00")),
                createDoctor("Dr. James Wilson", "jwilson@smartclinic.com", "pass123", "Orthopedics", "555-0104", "LIC004",
                    Arrays.asList("09:00", "10:00", "14:00", "15:00")),
                createDoctor("Dr. Lisa Martinez", "lmartinez@smartclinic.com", "pass123", "Dermatology", "555-0105", "LIC005",
                    Arrays.asList("11:00", "12:00", "13:00", "16:00", "17:00"))
            );
            doctorRepository.saveAll(doctors);
            System.out.println("Doctors seeded.");
        }

        // Seed Patients
        if (patientRepository.count() == 0) {
            List<Patient> patients = Arrays.asList(
                createPatient("Alice Brown", "alice@example.com", "pass123", "555-1001", LocalDate.of(1990, 5, 15), "Female", "A+"),
                createPatient("Bob Smith", "bob@example.com", "pass123", "555-1002", LocalDate.of(1985, 8, 22), "Male", "O+"),
                createPatient("Carol White", "carol@example.com", "pass123", "555-1003", LocalDate.of(1995, 3, 10), "Female", "B+"),
                createPatient("David Lee", "david@example.com", "pass123", "555-1004", LocalDate.of(1978, 11, 30), "Male", "AB-"),
                createPatient("Emma Davis", "emma@example.com", "pass123", "555-1005", LocalDate.of(2000, 7, 4), "Female", "O-")
            );
            patientRepository.saveAll(patients);
            System.out.println("Patients seeded.");
        }

        // Seed Appointments
        if (appointmentRepository.count() == 0 && doctorRepository.count() > 0 && patientRepository.count() > 0) {
            Doctor d1 = doctorRepository.findAll().get(0);
            Doctor d2 = doctorRepository.findAll().get(1);
            Patient p1 = patientRepository.findAll().get(0);
            Patient p2 = patientRepository.findAll().get(1);
            Patient p3 = patientRepository.findAll().get(2);

            List<Appointment> appointments = Arrays.asList(
                createAppointment(d1, p1, LocalDateTime.now().plusDays(1).withHour(9).withMinute(0), "Chest pain checkup"),
                createAppointment(d1, p2, LocalDateTime.now().plusDays(1).withHour(10).withMinute(0), "Routine checkup"),
                createAppointment(d2, p3, LocalDateTime.now().plusDays(2).withHour(9).withMinute(0), "Headache consultation"),
                createAppointment(d2, p1, LocalDateTime.now().plusDays(3).withHour(14).withMinute(0), "Follow-up"),
                createAppointment(d1, p3, LocalDateTime.now().plusDays(4).withHour(11).withMinute(0), "Annual physical")
            );
            appointmentRepository.saveAll(appointments);
            System.out.println("Appointments seeded.");
        }
    }

    private Doctor createDoctor(String name, String email, String password, String speciality,
                                  String phone, String license, List<String> times) {
        Doctor d = new Doctor();
        d.setName(name);
        d.setEmail(email);
        d.setPassword(passwordEncoder.encode(password));
        d.setSpeciality(speciality);
        d.setPhoneNumber(phone);
        d.setLicenseNumber(license);
        d.setAvailableTimes(times);
        d.setIsActive(true);
        return d;
    }

    private Patient createPatient(String name, String email, String password, String phone,
                                    LocalDate dob, String gender, String bloodGroup) {
        Patient p = new Patient();
        p.setName(name);
        p.setEmail(email);
        p.setPassword(passwordEncoder.encode(password));
        p.setPhoneNumber(phone);
        p.setDateOfBirth(dob);
        p.setGender(gender);
        p.setBloodGroup(bloodGroup);
        p.setIsActive(true);
        return p;
    }

    private Appointment createAppointment(Doctor doctor, Patient patient, LocalDateTime time, String reason) {
        Appointment a = new Appointment();
        a.setDoctor(doctor);
        a.setPatient(patient);
        a.setAppointmentTime(time);
        a.setReason(reason);
        a.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        a.setCreatedAt(LocalDateTime.now());
        return a;
    }
}
