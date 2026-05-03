package org.example.patientmgtsystem.backend;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentRepository implements Repository<Appointment, String> {

    private static final String FILE_PATH = "appointments.csv";
    private final ArrayList<Appointment> appointments = new ArrayList<>();

    @Override
    public void add(Appointment appointment) throws PatientException {
        if (appointment == null) throw new PatientException("Appointment cannot be null.");
        appointments.add(appointment);
    }

    @Override
    public void remove(String id) throws PatientException {
        Appointment target = findById(id);
        appointments.remove(target);
    }

    @Override
    public Appointment findById(String id) throws PatientException {
        for (Appointment a : appointments) {
            if (a.getAppointmentId().equalsIgnoreCase(id)) return a;
        }
        throw new PatientException("No appointment found with ID: " + id);
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<>(appointments);
    }

    public List<Appointment> findByPatientId(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getPatientId().equalsIgnoreCase(patientId)) result.add(a);
        }
        return result;
    }

    public List<Appointment> findByDoctorId(String doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getDoctorId().equalsIgnoreCase(doctorId)) result.add(a);
        }
        return result;
    }

    /** Count SCHEDULED appointments for a doctor on a specific date */
    public int countScheduled(String doctorId, String date) {
        int count = 0;
        for (Appointment a : appointments) {
            if (a.getDoctorId().equalsIgnoreCase(doctorId)
                    && a.getDate().equals(date)
                    && a.getStatus() == Appointment.Status.SCHEDULED) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void saveToFile() throws PatientException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Appointment a : appointments) {
                writer.write(a.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PatientException("Failed to save appointments: " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile() throws PatientException {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        appointments.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) appointments.add(Appointment.fromCsv(line));
            }
        } catch (IOException e) {
            throw new PatientException("Failed to load appointments: " + e.getMessage());
        }
    }
}
