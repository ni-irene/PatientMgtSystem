package org.example.patientmgtsystem.backend;

public class Appointment implements Comparable<Appointment> {

    public enum Status { SCHEDULED, CANCELLED, COMPLETED }

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private String date;          // format: YYYY-MM-DD
    private String dayOfWeek;     // e.g. "Monday"
    private Status status;

    public Appointment(String appointmentId, String patientId, String doctorId,
                       String date, String dayOfWeek, Status status) {
        this.appointmentId = appointmentId;
        this.patientId     = patientId;
        this.doctorId      = doctorId;
        this.date          = date;
        this.dayOfWeek     = dayOfWeek;
        this.status        = status;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getAppointmentId()               { return appointmentId; }
    public void   setAppointmentId(String id)      { this.appointmentId = id; }
    public String getPatientId()                   { return patientId; }
    public void   setPatientId(String id)          { this.patientId = id; }
    public String getDoctorId()                    { return doctorId; }
    public void   setDoctorId(String id)           { this.doctorId = id; }
    public String getDate()                        { return date; }
    public void   setDate(String date)             { this.date = date; }
    public String getDayOfWeek()                   { return dayOfWeek; }
    public void   setDayOfWeek(String day)         { this.dayOfWeek = day; }
    public Status getStatus()                      { return status; }
    public void   setStatus(Status status)         { this.status = status; }

    @Override
    public int compareTo(Appointment other) {
        return this.date.compareTo(other.date);
    }

    // ── CSV: appointmentId,patientId,doctorId,date,dayOfWeek,status ──────────
    public String toCsv() {
        return String.join(",", appointmentId, patientId, doctorId, date, dayOfWeek, status.name());
    }

    public static Appointment fromCsv(String line) throws PatientException {
        String[] p = line.split(",", -1);
        if (p.length != 6) throw new PatientException("Corrupted appointment record: " + line);
        try {
            return new Appointment(p[0].trim(), p[1].trim(), p[2].trim(),
                    p[3].trim(), p[4].trim(), Status.valueOf(p[5].trim()));
        } catch (IllegalArgumentException e) {
            throw new PatientException("Invalid status in appointment record: " + line);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] Patient: %s → Dr: %s | %s (%s) | %s",
                appointmentId, patientId, doctorId, date, dayOfWeek, status);
    }
}
