module com.dixiesystems.compiladorfinal {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens com.dixiesystems.compiladorfinal to javafx.fxml;
    exports com.dixiesystems.compiladorfinal;
}