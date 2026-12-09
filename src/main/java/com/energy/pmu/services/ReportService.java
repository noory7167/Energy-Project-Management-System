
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

    // Projects Overview Report

    public void exportProjectsReport(File outputFile)
            throws Exception {

        exportProjectsReport(outputFile, null);
    }

    public void exportProjectsReport(
            File outputFile,
            Collection<Integer> projectIds)
            throws Exception {

        JasperExportManager.exportReportToPdfFile(
                generateProjectsReport(projectIds),
                outputFile.getAbsolutePath());
    }

    public JasperPrint generateProjectsReport(
            Collection<Integer> projectIds)
            throws Exception {

        Map<String, Object> parameters = new HashMap<>();

        parameters.put("PROJECT_IDS", projectIds);

        return generateReport(
                "/reports/ProjectsOverviewReport.jrxml",
                projectIds,
                parameters);
    }

    // Financial Performance Report

    public void exportFinancialReport(
            File outputFile,
            Collection<Integer> projectIds,
            String currency)
            throws Exception {

        JasperExportManager.exportReportToPdfFile(
                generateFinancialReport(projectIds, currency),
                outputFile.getAbsolutePath());
    }

    public JasperPrint generateFinancialReport(
            Collection<Integer> projectIds,
            String currency)
            throws Exception {

        if (!"ILS".equals(currency)
                && !"USD".equals(currency)
                && !"EUR".equals(currency)) {

            throw new IllegalArgumentException(
                    "Please select a valid currency.");
        }

        Map<String, Object> parameters = new HashMap<>();

        parameters.put("PROJECT_IDS", projectIds);
        parameters.put("REPORT_CURRENCY", currency);

        return generateReport(
                "/reports/FinancialPerformanceReport.jrxml",
                projectIds,
                parameters);
    }

    // Shared Report Generation

    private JasperPrint generateReport(
            String reportPath,
            Collection<Integer> projectIds,
            Map<String, Object> parameters)
            throws Exception {

        if (projectIds != null && projectIds.isEmpty()) {

            throw new IllegalArgumentException(
                    "No projects to export.");
        }

        try (Connection connection =
                     DatabaseConnection.getConnection();

             InputStream reportStream =
                     getClass().getResourceAsStream(reportPath)) {

            if (reportStream == null) {

                throw new IllegalStateException(
                        "Report template not found: " + reportPath);
            }

            URL banner = getClass().getResource(
                    "/reports/assets/energy-banner.jpg");

            if (banner == null) {

                throw new IllegalStateException(
                        "Report banner not found.");
            }

            parameters.put(
                    "BANNER_PATH",
                    banner.toExternalForm());

            System.setProperty(
                    "net.sf.jasperreports.compiler.java",
                    "net.sf.jasperreports.jdt.JRJdtCompiler");

            JasperReport report =
                    JasperCompileManager.compileReport(reportStream);

            return JasperFillManager.fillReport(
                    report,
                    parameters,
                    connection);
        }
    }
    public void exportStatusReport(
        File outputFile,
        Collection<Integer> projectIds)
        throws Exception {

    JasperExportManager.exportReportToPdfFile(
            generateStatusReport(projectIds),
            outputFile.getAbsolutePath());
}

public JasperPrint generateStatusReport(
        Collection<Integer> projectIds)
        throws Exception {

    Map<String, Object> parameters = new HashMap<>();

    parameters.put("PROJECT_IDS", projectIds);

    return generateReport(
            "/reports/ProjectStatusReport.jrxml",
            projectIds,
            parameters);
}
}
