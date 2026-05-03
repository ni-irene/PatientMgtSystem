package org.example.patientmgtsystem.backend;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * HospitalManager is the central orchestrator of the hospital.
 * It manages doctors and coordinates patient-to-doctor assignments
 * based on doctor availability (day schedule + capacity).
 */
public class HospitalManager {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DoctorRepository doctorRepo;
    private final AppointmentRepository appointmentRepo;
    private final PatientRepository patientRepo;

    public HospitalManager() {
        doctorRepo      = new DoctorRepository();
        appointmentRepo = new AppointmentRepository();
        patientRepo     = new PatientRepository();
        loadAll();
    }

    private void loadAll() {
        try { doctorRepo.loadFromFile();      } catch (PatientException e) { warn(e); }
        try { appointmentRepo.loadFromFile(); } catch (PatientException e) { warn(e); }
        try { patientRepo.loadFromFile();     } catch (PatientException e) { warn(e); }
    }

    // ── Doctor management ────────────────────────────────────────────────────

    public void registerDoctor(String id, String name, String specialization,
                               int maxPerDay, List<String> days) throws PatientException {
        validateNotBlank(id, "Doctor ID");
        validateNotBlank(name, "Doctor name");
        validateNotBlank(specialization, "Specialization");
        if (maxPerDay <= 0) throw new PatientException("Max patients per day must be greater than 0.");
        if (days == null || days.isEmpty()) throw new PatientException("At least one available day is required.");
        doctorRepo.add(new Doctor(id.trim(), name.trim(), specialization.trim(), true, maxPerDay, days));
        doctorRepo.saveToFile();
    }

    public void removeDoctor(String id) throws PatientException {
        validateNotBlank(id, "Doctor ID");
        // cancel all future appointments for this doctor
        for (Appointment a : appointmentRepo.findByDoctorId(id.trim())) {
            if (a.getStatus() == Appointment.Status.SCHEDULED) {
                a.setStatus(Appointment.Status.CANCELLED);
            }
        }
        doctorRepo.remove(id.trim());
        doctorRepo.saveToFile();
        appointmentRepo.saveToFile();
    }

    public void setDoctorAvailability(String id, boolean available) throws PatientException {
        validateNotBlank(id, "Doctor ID");
        Doctor d = doctorRepo.findById(id.trim());
        d.setAvailable(available);
        doctorRepo.saveToFile();
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    public List<Doctor> getAvailableDoctors() {
        return doctorRepo.findAvailable();
    }

    public List<Doctor> getAvailableDoctorsOnDay(String day) {
        return doctorRepo.findAvailableOnDay(day);
    }

    public Doctor getDoctorById(String id) throws PatientException {
        return doctorRepo.findById(id);
    }

    public List<Doctor> getSortedDoctors() {
        List<Doctor> list = doctorRepo.findAll();
        Collections.sort(list);
        return list;
    }

    // ── Patient assignment ───────────────────────────────────────────────────

    /**
     * Assigns a patient to a doctor on the given date.
     * Rules enforced by the hospital:
     *  1. Patient must exist.
     *  2. Doctor must exist and be marked available.
     *  3. Doctor must work on the day-of-week of the chosen date.
     *  4. Doctor must not have reached their maxPatientsPerDay on that date.
     *  5. Patient must not already have a SCHEDULED appointment on the same date.
     */
    public Appointment assignPatientToDoctor(String patientId, String doctorId,
                                             String date) throws PatientException {
        validateNotBlank(patientId, "Patient ID");
        validateNotBlank(doctorId,  "Doctor ID");
        validateNotBlank(date,      "Date");

        // 1. Validate patient exists
        patientRepo.findById(patientId.trim());

        // 2. Validate doctor exists and is available
        Doctor doctor = doctorRepo.findById(doctorId.trim());
        if (!doctor.isAvailable())
            throw new PatientException("Dr. " + doctor.getName() + " is currently unavailable.");

        // 3. Validate date format and day-of-week
        LocalDate localDate = parseDate(date.trim());
        String dayOfWeek = localDate.getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH);
        if (!doctor.isAvailableOnDay(dayOfWeek))
            throw new PatientException("Dr. " + doctor.getName()
                    + " does not work on " + dayOfWeek + "s. Available days: "
                    + doctor.getAvailableDaysDisplay());

        // 4. Check capacity
        int booked = appointmentRepo.countScheduled(doctorId.trim(), date.trim());
        if (booked >= doctor.getMaxPatientsPerDay())
            throw new PatientException("Dr. " + doctor.getName()
                    + " has reached the maximum of " + doctor.getMaxPatientsPerDay()
                    + " patients on " + date + ".");

        // 5. Check patient not already booked that day
        for (Appointment a : appointmentRepo.findByPatientId(patientId.trim())) {
            if (a.getDate().equals(date.trim()) && a.getStatus() == Appointment.Status.SCHEDULED)
                throw new PatientException("Patient " + patientId
                        + " already has a scheduled appointment on " + date + ".");
        }

        String apptId = "APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Appointment appointment = new Appointment(
                apptId, patientId.trim(), doctorId.trim(),
                date.trim(), dayOfWeek, Appointment.Status.SCHEDULED);
        appointmentRepo.add(appointment);
        appointmentRepo.saveToFile();
        return appointment;
    }

    public void cancelAppointment(String appointmentId) throws PatientException {
        validateNotBlank(appointmentId, "Appointment ID");
        Appointment a = appointmentRepo.findById(appointmentId.trim());
        if (a.getStatus() == Appointment.Status.CANCELLED)
            throw new PatientException("Appointment is already cancelled.");
        a.setStatus(Appointment.Status.CANCELLED);
        appointmentRepo.saveToFile();
    }

    public void completeAppointment(String appointmentId) throws PatientException {
        validateNotBlank(appointmentId, "Appointment ID");
        Appointment a = appointmentRepo.findById(appointmentId.trim());
        if (a.getStatus() != Appointment.Status.SCHEDULED)
            throw new PatientException("Only SCHEDULED appointments can be marked complete.");
        a.setStatus(Appointment.Status.COMPLETED);
        appointmentRepo.saveToFile();
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepo.findAll();
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) throws PatientException {
        validateNotBlank(doctorId, "Doctor ID");
        return appointmentRepo.findByDoctorId(doctorId.trim());
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) throws PatientException {
        validateNotBlank(patientId, "Patient ID");
        return appointmentRepo.findByPatientId(patientId.trim());
    }

    // ── Patient passthrough (so UI only needs HospitalManager) ───────────────

    public void addPatient(String id, String name, String ageStr,
                           String diagnosis, String contact) throws PatientException {
        validateNotBlank(id, "ID");
        validateNotBlank(name, "Name");
        validateNotBlank(diagnosis, "Diagnosis");
        validateNotBlank(contact, "Contact number");
        int age = parseAge(ageStr);
        patientRepo.add(new Patient(id.trim(), name.trim(), age, diagnosis.trim(), contact.trim()));
        patientRepo.saveToFile();
    }

    public void removePatient(String id) throws PatientException {
        validateNotBlank(id, "ID");
        patientRepo.remove(id.trim());
        patientRepo.saveToFile();
    }

    public Patient searchPatientById(String id) throws PatientException {
        validateNotBlank(id, "ID");
        return patientRepo.findById(id.trim());
    }

    public List<Patient> searchPatientsByName(String name) throws PatientException {
        validateNotBlank(name, "Name");
        return patientRepo.searchByName(name.trim());
    }

    public List<Patient> getAllPatients() { return patientRepo.findAll(); }

    public List<Patient> getSortedPatientsByName() {
        List<Patient> list = patientRepo.findAll();
        Collections.sort(list);
        return list;
    }

    public List<Patient> getSortedPatientsByAge() {
        List<Patient> list = patientRepo.findAll();
        list.sort((a, b) -> Integer.compare(a.getAge(), b.getAge()));
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void validateNotBlank(String value, String field) throws PatientException {
        if (value == null || value.isBlank())
            throw new PatientException(field + " cannot be empty.");
    }

    private int parseAge(String ageStr) throws PatientException {
        try {
            int age = Integer.parseInt(ageStr.trim());
            if (age < 0 || age > 150) throw new PatientException("Age must be between 0 and 150.");
            return age;
        } catch (NumberFormatException e) {
            throw new PatientException("Age must be a valid number.");
        }
    }

    private LocalDate parseDate(String date) throws PatientException {
        try {
            return LocalDate.parse(date, DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new PatientException("Date must be in YYYY-MM-DD format.");
        }
    }

    private void warn(Exception e) {
        System.err.println("Warning: " + e.getMessage());
    }
}
