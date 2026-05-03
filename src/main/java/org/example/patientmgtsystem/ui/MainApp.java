package org.example.patientmgtsystem.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import org.example.patientmgtsystem.backend.HospitalManager;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        HospitalManager hospitalManager = new HospitalManager();

        // ── Patients tab ──────────────────────────────────────────────────────
        FXMLLoader patientLoader = new FXMLLoader(
                MainApp.class.getResource("/org/example/patientmgtsystem/main-view.fxml"));
        Tab patientTab = new Tab("🧑‍⚕️ Patients", patientLoader.load());
        patientTab.setClosable(false);
        MainController mainCtrl = patientLoader.getController();
        mainCtrl.setHospitalManager(hospitalManager);

        // ── Doctors tab ───────────────────────────────────────────────────────
        FXMLLoader doctorLoader = new FXMLLoader(
                MainApp.class.getResource("/org/example/patientmgtsystem/doctor-view.fxml"));
        Tab doctorTab = new Tab("👨‍⚕️ Doctors", doctorLoader.load());
        doctorTab.setClosable(false);
        DoctorController doctorCtrl = doctorLoader.getController();
        doctorCtrl.setHospitalManager(hospitalManager);

        // ── Appointments tab ──────────────────────────────────────────────────
        FXMLLoader apptLoader = new FXMLLoader(
                MainApp.class.getResource("/org/example/patientmgtsystem/appointment-view.fxml"));
        Tab apptTab = new Tab("📅 Appointments", apptLoader.load());
        apptTab.setClosable(false);
        AppointmentController apptCtrl = apptLoader.getController();
        apptCtrl.setHospitalManager(hospitalManager);

        TabPane tabPane = new TabPane(patientTab, doctorTab, apptTab);
        Scene scene = new Scene(tabPane, 980, 680);
        stage.setTitle("🏥 Hospital Patient Management System");
        stage.setScene(scene);
        stage.show();
    }
}
