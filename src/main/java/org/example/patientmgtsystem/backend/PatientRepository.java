package org.example.patientmgtsystem.backend;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PatientRepository implements Repository<Patient, String> {

    private static final String FILE_PATH = "patients.csv";
    private final ArrayList<Patient> patients = new ArrayList<>();

    @Override
    public void add(Patient patient) throws PatientException {
        if (patient == null) throw new PatientException("Patient cannot be null.");
        if (patient.getId() == null || patient.getId().isBlank())
            throw new PatientException("Patient ID is required.");
        for (Patient p : patients) {
            if (p.getId().equalsIgnoreCase(patient.getId()))
                throw new PatientException("Patient with ID '" + patient.getId() + "' already exists.");
        }
        patients.add(patient);
    }

    @Override
    public void remove(String id) throws PatientException {
        Patient target = findById(id);
        patients.remove(target);
    }

    @Override
    public Patient findById(String id) throws PatientException {
        for (Patient p : patients) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        throw new PatientException("No patient found with ID: " + id);
    }

    @Override
    public List<Patient> findAll() {
        return new ArrayList<>(patients);
    }

    @Override
    public void saveToFile() throws PatientException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Patient p : patients) {
                writer.write(p.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PatientException("Failed to save data: " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile() throws PatientException {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        patients.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) patients.add(Patient.fromCsv(line));
            }
        } catch (IOException e) {
            throw new PatientException("Failed to load data: " + e.getMessage());
        }
    }

    /** Returns patients whose name contains the query (case-insensitive) */
    public List<Patient> searchByName(String query) {
        List<Patient> results = new ArrayList<>();
        for (Patient p : patients) {
            if (p.getName().toLowerCase().contains(query.toLowerCase())) results.add(p);
        }
        return results;
    }
}
