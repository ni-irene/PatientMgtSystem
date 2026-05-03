package org.example.patientmgtsystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.patientmgtsystem.backend.Doctor;
import org.example.patientmgtsystem.backend.HospitalManager;
import org.example.patientmgtsystem.backend.PatientException;
import org.example.patientmgtsystem.util.AppLogger;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DoctorController {

    @FXML private TextField tfDoctorId;
    @FXML private TextField tfDoctorName;
    @FXML private TextField tfSpecialization;
    @FXML private TextField tfMaxPerDay;
    @FXML private TextField tfDays;          // comma-separated e.g. "Monday,Wednesday,Friday"

    @FXML private TextField tfDoctorSearch;

    @FXML private TableView<Doctor> tableDoctors;
    @FXML private TableColumn<Doctor, String>  colDId;
    @FXML private TableColumn<Doctor, String>  colDName;
    @FXML private TableColumn<Doctor, String>  colDSpec;
    @FXML private TableColumn<Doctor, Boolean> colDAvail;
    @FXML private TableColumn<Doctor, Integer> colDMax;
    @FXML private TableColumn<Doctor, String>  colDDays;

    @FXML private Label lblDoctorStatus;

    private HospitalManager hospitalManager;
    private final ObservableList<Doctor> tableData = FXCollections.observableArrayList();

    /** Called by MainController to inject the shared HospitalManager */
    public void setHospitalManager(HospitalManager manager) {
        this.hospitalManager = manager;
        colDId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDSpec.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        colDAvail.setCellValueFactory(new PropertyValueFactory<>("available"));
        colDMax.setCellValueFactory(new PropertyValueFactory<>("maxPatientsPerDay"));
        colDDays.setCellValueFactory(new PropertyValueFactory<>("availableDaysDisplay"));
        tableDoctors.setItems(tableData);
        refresh(hospitalManager.getAllDoctors());
    }

    @FXML
    private void onAddDoctor() {
        try {
            List<String> days = parseDays(tfDays.getText());
            hospitalManager.registerDoctor(
                    tfDoctorId.getText(), tfDoctorName.getText(),
                    tfSpecialization.getText(),
                    Integer.parseInt(tfMaxPerDay.getText().trim()),
                    days);
            refresh(hospitalManager.getAllDoctors());
            showSuccess("Doctor registered successfully.");
            clearInputs();
            AppLogger.info("Registered doctor: " + tfDoctorId.getText());
        } catch (PatientException e) {
            showError(e.getMessage());
            AppLogger.error("Register doctor failed: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Max patients per day must be a valid number.");
        }
    }

    @FXML
    private void onRemoveDoctor() {
        try {
            hospitalManager.removeDoctor(tfDoctorId.getText());
            refresh(hospitalManager.getAllDoctors());
            showSuccess("Doctor removed.");
            clearInputs();
            AppLogger.info("Removed doctor: " + tfDoctorId.getText());
        } catch (PatientException e) {
            showError(e.getMessage());
            AppLogger.error("Remove doctor failed: " + e.getMessage());
        }
    }

    @FXML
    private void onSetAvailable() {
        try {
            hospitalManager.setDoctorAvailability(tfDoctorId.getText(), true);
            refresh(hospitalManager.getAllDoctors());
            showSuccess("Doctor marked as Available.");
            AppLogger.info("Doctor " + tfDoctorId.getText() + " set available.");
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onSetUnavailable() {
        try {
            hospitalManager.setDoctorAvailability(tfDoctorId.getText(), false);
            refresh(hospitalManager.getAllDoctors());
            showSuccess("Doctor marked as Unavailable.");
            AppLogger.info("Doctor " + tfDoctorId.getText() + " set unavailable.");
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onShowAvailable() {
        refresh(hospitalManager.getAvailableDoctors());
        showSuccess("Showing available doctors.");
    }

    @FXML
    private void onShowAll() {
        refresh(hospitalManager.getAllDoctors());
        showSuccess("Showing all doctors.");
    }

    @FXML
    private void onSearchByDay() {
        String day = tfDoctorSearch.getText().trim();
        if (day.isBlank()) { showError("Enter a day name to search."); return; }
        List<Doctor> results = hospitalManager.getAvailableDoctorsOnDay(day);
        if (results.isEmpty()) showError("No available doctors on " + day + ".");
        else { refresh(results); showSuccess(results.size() + " doctor(s) available on " + day + "."); }
        AppLogger.info("Search doctors by day: " + day);
    }

    @FXML
    private void onSortDoctors() {
        refresh(hospitalManager.getSortedDoctors());
        showSuccess("Sorted by name.");
    }

    @FXML
    private void onSelectRow() {
        Doctor selected = tableDoctors.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        tfDoctorId.setText(selected.getId());
        tfDoctorName.setText(selected.getName());
        tfSpecialization.setText(selected.getSpecialization());
        tfMaxPerDay.setText(String.valueOf(selected.getMaxPatientsPerDay()));
        tfDays.setText(selected.getAvailableDaysDisplay());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<String> parseDays(String raw) throws PatientException {
        if (raw == null || raw.isBlank()) throw new PatientException("Available days cannot be empty.");
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private void refresh(List<Doctor> list) { tableData.setAll(list); }

    private void showSuccess(String msg) {
        lblDoctorStatus.setStyle("-fx-text-fill: #2e7d32;");
        lblDoctorStatus.setText("✔ " + msg);
    }

    private void showError(String msg) {
        lblDoctorStatus.setStyle("-fx-text-fill: #c62828;");
        lblDoctorStatus.setText("✘ " + msg);
    }

    private void clearInputs() {
        tfDoctorId.clear(); tfDoctorName.clear(); tfSpecialization.clear();
        tfMaxPerDay.clear(); tfDays.clear();
    }
}
