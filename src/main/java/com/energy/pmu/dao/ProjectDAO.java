

package com.energy.pmu.dao;

import com.energy.pmu.database.DatabaseConnection;
import com.energy.pmu.models.ProjectSummary;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {

    public List<ProjectSummary> getAllProjects()
            throws SQLException {

        List<ProjectSummary> projects = new ArrayList<>();

        String sql = "SELECT p.projectid, "
        + "p.projectreferencenumber, "
        + "p.projectname, p.area, "
        + "COALESCE(p.adjustedbudget, "
        + "p.initialestimatedbudget) AS budget, "
        + "p.budgetcurrency, p.projectstatus, "
        + "p.projecttype, p.expectedcompletiondate, "
        + "EXISTS (SELECT 1 FROM public.funding f "
        + "WHERE f.projectid = p.projectid "
        + "AND f.fundingstatus = 'Approved' "
        + "AND f.currency = p.budgetcurrency "
        + "AND COALESCE(p.adjustedbudget, "
        + "p.initialestimatedbudget) > f.fundingamount "
        + "AND p.projectstatus NOT IN "
        + "('Closed', 'Cancelled', 'Rejected')) "
        + "AS fundinggap "
        + "FROM public.project p "
        + "ORDER BY p.projectid DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                BigDecimal amount = rs.getBigDecimal("budget");

                String budget = amount == null
                        ? "N/A"
                        : String.format("%,.2f", amount)
                        + " " + rs.getString("budgetcurrency");

                ProjectSummary project = new ProjectSummary(
                        rs.getInt("projectid"),
                        rs.getString("projectreferencenumber"),
                        rs.getString("projectname"),
                        rs.getString("area"),
                        budget,
                        rs.getString("projectstatus"),
                        rs.getString("projecttype"),
                        rs.getObject("expectedcompletiondate",
                                     LocalDate.class)
                );
project.setFundingGap(rs.getBoolean("fundinggap"));
                projects.add(project);
            }
        }

        return projects;
    }
}
