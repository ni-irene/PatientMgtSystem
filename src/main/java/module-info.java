module org.example.patientmgtsystem {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens org.example.patientmgtsystem            to javafx.fxml;
    opens org.example.patientmgtsystem.ui         to javafx.fxml;
    opens org.example.patientmgtsystem.backend    to javafx.base, javafx.fxml;
    opens org.example.patientmgtsystem.util       to javafx.base;

    exports org.example.patientmgtsystem;
    exports org.example.patientmgtsystem.ui;
    exports org.example.patientmgtsystem.backend;
    exports org.example.patientmgtsystem.util;
}
