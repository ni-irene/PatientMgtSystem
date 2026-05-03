package org.example.patientmgtsystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.patientmgtsystem.backend.HospitalManager;
import org.example.patientmgtsystem.backend.Patient;
import org.example.patientmgtsystem.backend.PatientException;
import org.example.patientmgtsystem.util.AppLogger;

import java.util.List;

public class MainController {

    @FXML private TextField tfId;
    @FXML private TextField tfName;
    @FXML private TextField tfAge;
    @FXML private TextField tfDiagnosis;
    @FXML private TextField tfContact;
    @FXML private TextField tfSearch;

    @FXML private TableView<Patient> tablePatients;
    @FXML private TableColumn<Patient, String>  colId;
    @FXML private TableColumn<Patient, String>  colName;
    @FXML private TableColumn<Patient, Integer> colAge;
    @FXML private TableColumn<Patient, String>  colDiagnosis;
    @FXML private TableColumn<Patient, String>  colContact;

    @FXML private Label lblStatus;

    private HospitalManager hospitalManager;
    private final ObservableList<Patient> tableData = FXCollections.observableArrayList();

    /** Called by MainApp after loading all controllers */
    public void setHospitalManager(HospitalManager manager) {
        this.hospitalManager = manager;
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colDiagnosis.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
        tablePatients.setItems(tableData);
        refresh(hospitalManager.getAllPatients());
        AppLogger.info("Application started.");
    }

    @FXML
    private void onAdd() {
        try {
            hospitalManager.addPatient(tfId.getText(), tfName.getText(),
                    tfAge.getText(), tfDiagnosis.getText(), tfContact.getText());
            refresh(hospitalManager.getAllPatients());
            showSuccess("Patient added successfully.");
            clearInputs();
            AppLogger.info("Added patient: " + tfId.getText());
        } catch (PatientException e) {
            showError(e.getMessage());
            AppLogger.error("Add failed: " + e.getMessage());
        }
    }

    @FXML
    private void onRemove() {
        try {
            hospitalManager.removePatient(tfId.getText());
            refresh(hospitalManager.getAllPatients());
            showSuccess("Patient removed.");
            clearInputs();
            AppLogger.info("Removed patient: " + tfId.getText());
        } catch (PatientException e) {
            showError(e.getMessage());
            AppLogger.error("Remove failed: " + e.getMessage());
        }
    }

    @FXML
    private void onSearchById() {
        try {
            Patient p = hospitalManager.searchPatientById(tfSearch.getText());
            refresh(List.of(p));
            showSuccess("Patient found.");
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onSearchByName() {
        try {
            List<Patient> results = hospitalManager.searchPatientsByName(tfSearch.getText());
            if (results.isEmpty()) showError("No patients found with that name.");
            else { refresh(results); showSuccess(results.size() + " patient(s) found."); }
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onSortByName() {
        refresh(hospitalManager.getSortedPatientsByName());
        showSuccess("Sorted by name.");
    }

    @FXML
    private void onSortByAge() {
        refresh(hospitalManager.getSortedPatientsByAge());
        showSuccess("Sorted by age.");
    }

    @FXML
    private void onShowAll() {
        refresh(hospitalManager.getAllPatients());
        showSuccess("Showing all patients.");
    }

    @FXML
    private void onClear() {
        clearInputs();
        tfSearch.clear();
        lblStatus.setText("");
    }

    private void refresh(List<Patient> list) { tableData.setAll(list); }

    private void showSuccess(String msg) {
        lblStatus.setStyle("-fx-text-fill: #2e7d32;");
        lblStatus.setText("✔ " + msg);
    }

    private void showError(String msg) {
        lblStatus.setStyle("-fx-text-fill: #c62828;");
        lblStatus.setText("✘ " + msg);
    }

    private void clearInputs() {
        tfId.clear(); tfName.clear(); tfAge.clear();
        tfDiagnosis.clear(); tfContact.clear();
    }
}
