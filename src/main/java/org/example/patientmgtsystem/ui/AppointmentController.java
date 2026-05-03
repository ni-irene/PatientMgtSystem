package org.example.patientmgtsystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import org.example.patientmgtsystem.backend.Appointment;
import org.example.patientmgtsystem.backend.HospitalManager;
import org.example.patientmgtsystem.backend.PatientException;
import org.example.patientmgtsystem.util.AppLogger;

import java.time.LocalDate;
import java.util.List;

public class AppointmentController {

    // ── Assignment inputs ─────────────────────────────────────────────────────
    @FXML private TextField tfApptPatientId;
    @FXML private TextField tfApptDoctorId;
    @FXML private DatePicker dpApptDate;

    // ── Action on existing appointment ────────────────────────────────────────
    @FXML private TextField tfApptId;

    // ── Filter / search ───────────────────────────────────────────────────────
    @FXML private TextField tfFilterId;
    @FXML private ComboBox<String> cbFilterType;   // "All" | "By Patient" | "By Doctor"

    // ── Table ─────────────────────────────────────────────────────────────────
    @FXML private TableView<Appointment> tableAppointments;
    @FXML private TableColumn<Appointment, String> colApptId;
    @FXML private TableColumn<Appointment, String> colApptPatient;
    @FXML private TableColumn<Appointment, String> colApptDoctor;
    @FXML private TableColumn<Appointment, String> colApptDate;
    @FXML private TableColumn<Appointment, String> colApptDay;
    @FXML private TableColumn<Appointment, String> colApptStatus;

    @FXML private Label lblApptStatus;

    private HospitalManager hospitalManager;
    private final ObservableList<Appointment> tableData = FXCollections.observableArrayList();

    public void setHospitalManager(HospitalManager manager) {
        this.hospitalManager = manager;
        colApptId.setCellValueFactory(new PropertyValueFactory<>("appointmentId"));
        colApptPatient.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colApptDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorId"));
        colApptDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colApptDay.setCellValueFactory(new PropertyValueFactory<>("dayOfWeek"));
        colApptStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        tableAppointments.setItems(tableData);
        cbFilterType.setItems(FXCollections.observableArrayList("All", "By Patient", "By Doctor"));
        cbFilterType.setValue("All");

        // Block past dates: disable any day before today, allow only today and future
        dpApptDate.setEditable(false);
        dpApptDate.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #9e9e9e;");
                }
            }
        });

        refresh(hospitalManager.getAllAppointments());
    }

    @FXML
    private void onAssign() {
        if (dpApptDate.getValue() == null) { showError("Please select a date."); return; }
        String date = dpApptDate.getValue().toString();
        try {
            Appointment a = hospitalManager.assignPatientToDoctor(
                    tfApptPatientId.getText(), tfApptDoctorId.getText(), date);
            refresh(hospitalManager.getAllAppointments());
            showSuccess("Appointment " + a.getAppointmentId() + " scheduled.");
            clearAssignInputs();
            AppLogger.info("Assigned patient " + tfApptPatientId.getText()
                    + " to doctor " + tfApptDoctorId.getText() + " on " + date);
        } catch (PatientException e) {
            showError(e.getMessage());
            AppLogger.error("Assignment failed: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        try {
            hospitalManager.cancelAppointment(tfApptId.getText());
            refresh(hospitalManager.getAllAppointments());
            showSuccess("Appointment cancelled.");
            AppLogger.info("Cancelled appointment: " + tfApptId.getText());
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onComplete() {
        try {
            hospitalManager.completeAppointment(tfApptId.getText());
            refresh(hospitalManager.getAllAppointments());
            showSuccess("Appointment marked as completed.");
            AppLogger.info("Completed appointment: " + tfApptId.getText());
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onFilter() {
        String type = cbFilterType.getValue();
        String id   = tfFilterId.getText().trim();
        try {
            List<Appointment> results;
            switch (type) {
                case "By Patient" -> results = hospitalManager.getAppointmentsByPatient(id);
                case "By Doctor"  -> results = hospitalManager.getAppointmentsByDoctor(id);
                default           -> results = hospitalManager.getAllAppointments();
            }
            refresh(results);
            showSuccess(results.size() + " appointment(s) found.");
        } catch (PatientException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onShowAll() {
        refresh(hospitalManager.getAllAppointments());
        showSuccess("Showing all appointments.");
    }

    @FXML
    private void onSelectRow() {
        Appointment selected = tableAppointments.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        tfApptId.setText(selected.getAppointmentId());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void refresh(List<Appointment> list) { tableData.setAll(list); }

    private void showSuccess(String msg) {
        lblApptStatus.setStyle("-fx-text-fill: #2e7d32;");
        lblApptStatus.setText("✔ " + msg);
    }

    private void showError(String msg) {
        lblApptStatus.setStyle("-fx-text-fill: #c62828;");
        lblApptStatus.setText("✘ " + msg);
    }

    private void clearAssignInputs() {
        tfApptPatientId.clear();
        tfApptDoctorId.clear();
        dpApptDate.setValue(null);
    }
}
