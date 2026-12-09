module com.energy.pmu {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    requires org.postgresql.jdbc;
    requires java.prefs;

    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.feather;

    requires java.persistence;
    requires org.hibernate.orm.core;

    // JasperReports
    requires net.sf.jasperreports.core;
    requires net.sf.jasperreports.pdf;
    requires net.sf.jasperreports.jdt;

    opens com.energy.pmu.controllers to javafx.fxml;
    opens com.energy.pmu to javafx.fxml;

    opens com.energy.pmu.models to org.hibernate.orm.core;

    exports com.energy.pmu;
}