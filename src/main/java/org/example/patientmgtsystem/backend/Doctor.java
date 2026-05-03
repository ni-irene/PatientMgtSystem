package org.example.patientmgtsystem.backend;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class Doctor implements Comparable<Doctor> {

    private String id;
    private String name;
    private String specialization;
    private boolean available;           // overall availability toggle
    private int maxPatientsPerDay;
    private final LinkedList<String> availableDays; // e.g. ["Monday","Wednesday"]

    public Doctor(String id, String name, String specialization,
                  boolean available, int maxPatientsPerDay, List<String> availableDays) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.available = available;
        this.maxPatientsPerDay = maxPatientsPerDay;
        this.availableDays = new LinkedList<>(availableDays);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getId()                          { return id; }
    public void   setId(String id)                 { this.id = id; }
    public String getName()                        { return name; }
    public void   setName(String name)             { this.name = name; }
    public String getSpecialization()              { return specialization; }
    public void   setSpecialization(String s)      { this.specialization = s; }
    public boolean isAvailable()                   { return available; }
    public void   setAvailable(boolean available)  { this.available = available; }
    public int    getMaxPatientsPerDay()            { return maxPatientsPerDay; }
    public void   setMaxPatientsPerDay(int max)     { this.maxPatientsPerDay = max; }
    public LinkedList<String> getAvailableDays()   { return availableDays; }

    /** Convenience: comma-joined days for display */
    public String getAvailableDaysDisplay() {
        return String.join(", ", availableDays);
    }

    public boolean isAvailableOnDay(String day) {
        return availableDays.stream().anyMatch(d -> d.equalsIgnoreCase(day));
    }

    @Override
    public int compareTo(Doctor other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    // ── CSV: id,name,specialization,available,maxPerDay,day1|day2|day3 ───────
    public String toCsv() {
        return String.join(",",
                id, name, specialization,
                String.valueOf(available),
                String.valueOf(maxPatientsPerDay),
                String.join("|", availableDays));
    }

    public static Doctor fromCsv(String line) throws DoctorException {
        String[] p = line.split(",", -1);
        if (p.length != 6) throw new DoctorException("Corrupted doctor record: " + line);
        try {
            List<String> days = p[5].isBlank()
                    ? new LinkedList<>()
                    : Arrays.asList(p[5].split("\\|"));
            return new Doctor(p[0].trim(), p[1].trim(), p[2].trim(),
                    Boolean.parseBoolean(p[3].trim()),
                    Integer.parseInt(p[4].trim()), days);
        } catch (NumberFormatException e) {
            throw new DoctorException("Invalid maxPatientsPerDay in record: " + line);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] Dr. %s | %s | %s | Max/day: %d | Days: %s",
                id, name, specialization,
                available ? "Available" : "Unavailable",
                maxPatientsPerDay, getAvailableDaysDisplay());
    }
}
