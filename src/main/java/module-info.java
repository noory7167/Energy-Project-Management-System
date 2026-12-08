module com.energy.pmu {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires java.prefs;

    opens com.energy.pmu to javafx.fxml;
    exports com.energy.pmu;
}