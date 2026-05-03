package org.example.patientmgtsystem.backend;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorRepository implements Repository<Doctor, String> {

    private static final String FILE_PATH = "doctors.csv";
    private final ArrayList<Doctor> doctors = new ArrayList<>();

    @Override
    public void add(Doctor doctor) throws PatientException {
        if (doctor == null) throw new PatientException("Doctor cannot be null.");
        if (doctor.getId() == null || doctor.getId().isBlank())
            throw new PatientException("Doctor ID is required.");
        for (Doctor d : doctors) {
            if (d.getId().equalsIgnoreCase(doctor.getId()))
                throw new PatientException("Doctor with ID '" + doctor.getId() + "' already exists.");
        }
        doctors.add(doctor);
    }

    @Override
    public void remove(String id) throws PatientException {
        Doctor target = findById(id);
        doctors.remove(target);
    }

    @Override
    public Doctor findById(String id) throws PatientException {
        for (Doctor d : doctors) {
            if (d.getId().equalsIgnoreCase(id)) return d;
        }
        throw new PatientException("No doctor found with ID: " + id);
    }

    @Override
    public List<Doctor> findAll() {
        return new ArrayList<>(doctors);
    }

    /** Returns all doctors that are marked available */
    public List<Doctor> findAvailable() {
        List<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.isAvailable()) result.add(d);
        }
        return result;
    }

    /** Returns available doctors on a specific day */
    public List<Doctor> findAvailableOnDay(String day) {
        List<Doctor> result = new ArrayList<>();
        for (Doctor d : doctors) {
            if (d.isAvailable() && d.isAvailableOnDay(day)) result.add(d);
        }
        return result;
    }

    @Override
    public void saveToFile() throws PatientException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Doctor d : doctors) {
                writer.write(d.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PatientException("Failed to save doctors: " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile() throws PatientException {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        doctors.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    try {
                        doctors.add(Doctor.fromCsv(line));
                    } catch (DoctorException e) {
                        System.err.println("Skipping bad doctor record: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            throw new PatientException("Failed to load doctors: " + e.getMessage());
        }
    }
}
