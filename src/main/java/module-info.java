module com.energy.pmu {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.feather;

    opens com.energy.pmu.controllers to javafx.fxml;
    opens com.energy.pmu to javafx.fxml;
    exports com.energy.pmu;
    
}