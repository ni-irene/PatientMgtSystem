package org.example.patientmgtsystem.backend;

public class Patient implements Comparable<Patient> {

    private String id;
    private String name;
    private int age;
    private String diagnosis;
    private String contactNumber;

    public Patient(String id, String name, int age, String diagnosis, String contactNumber) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.diagnosis = diagnosis;
        this.contactNumber = contactNumber;
    }

    // Getters & Setters
    public String getId()                        { return id; }
    public void   setId(String id)               { this.id = id; }
    public String getName()                      { return name; }
    public void   setName(String name)           { this.name = name; }
    public int    getAge()                       { return age; }
    public void   setAge(int age)                { this.age = age; }
    public String getDiagnosis()                 { return diagnosis; }
    public void   setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getContactNumber()             { return contactNumber; }
    public void   setContactNumber(String c)     { this.contactNumber = c; }

    /** Natural order: by name */
    @Override
    public int compareTo(Patient other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    /** CSV line: id,name,age,diagnosis,contactNumber */
    public String toCsv() {
        return String.join(",", id, name, String.valueOf(age), diagnosis, contactNumber);
    }

    public static Patient fromCsv(String line) throws PatientException {
        String[] parts = line.split(",", -1);
        if (parts.length != 5) throw new PatientException("Corrupted record: " + line);
        try {
            return new Patient(parts[0].trim(), parts[1].trim(),
                    Integer.parseInt(parts[2].trim()), parts[3].trim(), parts[4].trim());
        } catch (NumberFormatException e) {
            throw new PatientException("Invalid age in record: " + line);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Age: %d | %s | %s", id, name, age, diagnosis, contactNumber);
    }
}
