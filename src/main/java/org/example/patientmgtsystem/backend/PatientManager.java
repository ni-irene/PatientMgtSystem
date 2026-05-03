package org.example.patientmgtsystem.backend;

import java.util.Collections;
import java.util.List;

public class PatientManager {

    private final PatientRepository repository;

    public PatientManager() {
        this.repository = new PatientRepository();
        try {
            repository.loadFromFile();
        } catch (PatientException e) {
            System.err.println("Warning: could not load saved data — " + e.getMessage());
        }
    }

    public void addPatient(String id, String name, String ageStr, String diagnosis, String contact)
            throws PatientException {
        validateNotBlank(id, "ID");
        validateNotBlank(name, "Name");
        validateNotBlank(diagnosis, "Diagnosis");
        validateNotBlank(contact, "Contact number");
        int age = parseAge(ageStr);
        repository.add(new Patient(id.trim(), name.trim(), age, diagnosis.trim(), contact.trim()));
        repository.saveToFile();
    }

    public void removePatient(String id) throws PatientException {
        validateNotBlank(id, "ID");
        repository.remove(id.trim());
        repository.saveToFile();
    }

    public Patient searchById(String id) throws PatientException {
        validateNotBlank(id, "ID");
        return repository.findById(id.trim());
    }

    public List<Patient> searchByName(String name) throws PatientException {
        validateNotBlank(name, "Name");
        return repository.searchByName(name.trim());
    }

    public List<Patient> getAllPatients() {
        return repository.findAll();
    }

    public List<Patient> getSortedByName() {
        List<Patient> list = repository.findAll();
        Collections.sort(list);
        return list;
    }

    public List<Patient> getSortedByAge() {
        List<Patient> list = repository.findAll();
        list.sort((a, b) -> Integer.compare(a.getAge(), b.getAge()));
        return list;
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void validateNotBlank(String value, String fieldName) throws PatientException {
        if (value == null || value.isBlank())
            throw new PatientException(fieldName + " cannot be empty.");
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
}
