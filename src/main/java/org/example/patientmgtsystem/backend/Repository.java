package org.example.patientmgtsystem.backend;

import java.util.List;

public interface Repository<T, ID> {
    void add(T item) throws PatientException;
    void remove(ID id) throws PatientException;
    T findById(ID id) throws PatientException;
    List<T> findAll();
    void saveToFile() throws PatientException;
    void loadFromFile() throws PatientException;
}
