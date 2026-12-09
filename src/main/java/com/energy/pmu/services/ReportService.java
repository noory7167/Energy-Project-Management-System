package com.energy.pmu.services;

import com.energy.pmu.database.DatabaseConnection;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.*;

public class ReportService {
    public void exportProjectsReport(File outputFile) throws Exception {
        exportProjectsReport(outputFile, null);
    }

    public void exportProjectsReport(File outputFile, Collection<Integer> projectIds)
            throws Exception {
        JasperExportManager.exportReportToPdfFile(
                generateProjectsReport(projectIds), outputFile.getAbsolutePath());
    }

    public JasperPrint generateProjectsReport(Collection<Integer> projectIds)
            throws Exception {
        if (projectIds != null && projectIds.isEmpty()) {
            throw new IllegalArgumentException("No projects to export.");
        }
        try (Connection connection = DatabaseConnection.getConnection();
             InputStream reportStream = getClass().getResourceAsStream(
                     "/reports/ProjectsOverviewReport.jrxml")) {
            if (reportStream == null) throw new IllegalStateException("Report template not found.");
            URL banner = getClass().getResource("/reports/assets/energy-banner.jpg");
            if (banner == null) throw new IllegalStateException("Report banner not found.");
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("BANNER_PATH", banner.toExternalForm());
            parameters.put("PROJECT_IDS", projectIds);
            System.setProperty("net.sf.jasperreports.compiler.java",
                    "net.sf.jasperreports.jdt.JRJdtCompiler");
            JasperReport report = JasperCompileManager.compileReport(reportStream);
            return JasperFillManager.fillReport(report, parameters, connection);
        }
    }
}
