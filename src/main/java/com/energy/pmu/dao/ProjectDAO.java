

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
    
public boolean createProject(
        String reference,
        String name,
        String type,
        String area,
        String description,
        LocalDate startDate,
        LocalDate expectedDate,
        BigDecimal budget,
        String currency) throws SQLException {

    String sql = "INSERT INTO public.project ("
            + "projectreferencenumber, "
            + "projectname, "
            + "projecttype, "
            + "area, "
            + "description, "
            + "startdate, "
            + "expectedcompletiondate, "
            + "initialestimatedbudget, "
            + "budgetcurrency, "
            + "projectstatus) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, reference);
        ps.setString(2, name);
        ps.setString(3, type);
        ps.setString(4, area);
        ps.setString(5, description);
        ps.setObject(6, startDate);
        ps.setObject(7, expectedDate);
        ps.setBigDecimal(8, budget);
        ps.setString(9, currency);
        ps.setString(10, "Registered");

        return ps.executeUpdate() == 1;
    }
}
public List<String> getProjectTypes() throws SQLException {

    List<String> types = new ArrayList<>();

    String sql = "SELECT DISTINCT projecttype "
               + "FROM public.project "
               + "WHERE projecttype IS NOT NULL "
               + "AND TRIM(projecttype) <> '' "
               + "ORDER BY projecttype";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            types.add(rs.getString("projecttype"));
        }
    }

    return types;
}
public List<String> getProjectAreas() throws SQLException {

    List<String> areas = new ArrayList<>();

    String sql = "SELECT DISTINCT area "
               + "FROM public.project "
               + "WHERE area IS NOT NULL "
               + "AND TRIM(area) <> '' "
               + "ORDER BY area";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            areas.add(rs.getString("area"));
        }
    }

    return areas;
}
}
