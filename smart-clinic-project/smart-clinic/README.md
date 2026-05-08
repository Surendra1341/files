# Smart Clinic Management System

A full-stack clinic management application built with Spring Boot, MySQL, and vanilla HTML/CSS/JS.

## Tech Stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA
- **Database**: MySQL 8.0
- **Auth**: JWT (JSON Web Tokens)
- **Frontend**: HTML5, CSS3, Vanilla JavaScript
- **Containerization**: Docker, Docker Compose
- **CI/CD**: GitHub Actions

---

## Project Structure

```
smart-clinic/
├── src/
│   └── main/
│       ├── java/com/smartclinic/
│       │   ├── SmartClinicApplication.java
│       │   ├── config/
│       │   │   ├── DataInitializer.java
│       │   │   └── SecurityConfig.java
│       │   ├── controller/
│       │   │   ├── AdminController.java
│       │   │   ├── AppointmentController.java
│       │   │   ├── DoctorController.java
│       │   │   ├── PatientController.java
│       │   │   └── PrescriptionController.java
│       │   ├── model/
│       │   │   ├── Admin.java
│       │   │   ├── Appointment.java
│       │   │   ├── Doctor.java
│       │   │   ├── Patient.java
│       │   │   └── Prescription.java
│       │   ├── repository/
│       │   │   ├── AdminRepository.java
│       │   │   ├── AppointmentRepository.java
│       │   │   ├── DoctorRepository.java
│       │   │   ├── PatientRepository.java
│       │   │   └── PrescriptionRepository.java
│       │   ├── security/
│       │   │   └── TokenService.java
│       │   └── service/
│       │       ├── AppointmentService.java
│       │       ├── DoctorService.java
│       │       ├── PatientService.java
│       │       └── PrescriptionService.java
│       └── resources/
│           ├── application.properties
│           └── static/
│               ├── admin/index.html
│               ├── doctor/index.html
│               └── patient/index.html
├── docs/
│   ├── schema-design.md
│   └── schema-design.sql
├── .github/workflows/ci.yml
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## Setup & Running

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0
- Docker (optional)

### 1. Create the database
```sql
CREATE DATABASE smart_clinic;
```

### 2. Configure `application.properties`
Update your MySQL credentials in `src/main/resources/application.properties`.

### 3. Run with Maven
```bash
mvn spring-boot:run
```

### 4. Run with Docker Compose
```bash
docker-compose up --build
```

---

## Default Credentials (seeded on first run)

| Role    | Email                    | Password |
|---------|--------------------------|----------|
| Admin   | admin@smartclinic.com    | admin123 |
| Doctor  | sarah@smartclinic.com    | pass123  |
| Doctor  | mchen@smartclinic.com    | pass123  |
| Patient | alice@example.com        | pass123  |
| Patient | bob@example.com          | pass123  |

---

## Frontend Portals

| Portal  | URL                              |
|---------|----------------------------------|
| Admin   | http://localhost:8080/admin/     |
| Doctor  | http://localhost:8080/doctor/    |
| Patient | http://localhost:8080/patient/   |

---

## REST API — cURL Examples

### Login as Doctor
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/doctors/login \
  -H "Content-Type: application/json" \
  -d '{"email":"sarah@smartclinic.com","password":"pass123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")
```

### Get All Doctors (Q24)
```bash
curl -s http://localhost:8080/api/doctors | python3 -m json.tool
```

### Get All Appointments for a Patient (Q25)
```bash
# Step 1: Login as patient
PATIENT_TOKEN=$(curl -s -X POST http://localhost:8080/api/patients/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"pass123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")

# Step 2: Fetch appointments
curl -s http://localhost:8080/api/appointments/my-appointments \
  -H "Authorization: Bearer $PATIENT_TOKEN" | python3 -m json.tool
```

### Get Doctors by Speciality (Q26)
```bash
curl -s http://localhost:8080/api/doctors/speciality/Cardiology | python3 -m json.tool
```

---

## SQL Stored Procedure Calls

```sql
-- Q21: Daily Appointment Report
CALL GetDailyAppointmentReportByDoctor(CURDATE());

-- Q22: Doctor with Most Patients by Month
CALL GetDoctorWithMostPatientsByMonth(2025, 5);

-- Q23: Doctor with Most Patients by Year
CALL GetDoctorWithMostPatientsByYear(2025);
```
