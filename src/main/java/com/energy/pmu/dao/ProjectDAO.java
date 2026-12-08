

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
import com.energy.pmu.models.Project;
import com.energy.pmu.models.FundingSummary;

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

public Project getProjectById(int projectId) throws SQLException {

    String sql = "SELECT projectid, projectreferencenumber, "
            + "projectname, projecttype, area, description, "
            + "startdate, expectedcompletiondate, "
            + "actualcompletiondate, initialestimatedbudget, "
            + "adjustedbudget, budgetcurrency, projectstatus "
            + "FROM public.project WHERE projectid = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, projectId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return new Project(
                        rs.getInt("projectid"),
                        rs.getString("projectreferencenumber"),
                        rs.getString("projectname"),
                        rs.getString("projecttype"),
                        rs.getString("area"),
                        rs.getString("description"),
                        rs.getObject("startdate", LocalDate.class),
                        rs.getObject("expectedcompletiondate", LocalDate.class),
                        rs.getObject("actualcompletiondate", LocalDate.class),
                        rs.getBigDecimal("initialestimatedbudget"),
                        rs.getBigDecimal("adjustedbudget"),
                        rs.getString("budgetcurrency"),
                        rs.getString("projectstatus")
                );
            }
        }
    }

    return null;
}

public FundingSummary getProjectFunding(int projectId)
        throws SQLException {

    String sql = "SELECT fundingamount, disbursedamount, "
            + "currency, fundingstatus "
            + "FROM public.funding "
            + "WHERE projectid = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, projectId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return new FundingSummary(
                        rs.getBigDecimal("fundingamount"),
                        rs.getBigDecimal("disbursedamount"),
                        rs.getString("currency"),
                        rs.getString("fundingstatus")
                );
            }
        }
    }

    return null;
}

public boolean updateProject(Project project)
        throws SQLException {

    String sql = "UPDATE public.project SET "
            + "projectreferencenumber = ?, "
            + "projectname = ?, "
            + "projecttype = ?, "
            + "area = ?, "
            + "description = ?, "
            + "startdate = ?, "
            + "expectedcompletiondate = ?, "
            + "actualcompletiondate = ?, "
            + "initialestimatedbudget = ?, "
            + "adjustedbudget = ?, "
            + "budgetcurrency = ?, "
            + "projectstatus = ? "
            + "WHERE projectid = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, project.getReference());

        ps.setString(2, project.getProjectName());

        ps.setString(3, project.getProjectType());

        ps.setString(4, project.getArea());

        ps.setString(5, project.getDescription());

        ps.setObject(6, project.getStartDate());

        ps.setObject(7, project.getExpectedCompletionDate());

        ps.setObject(8, project.getActualCompletionDate());

        ps.setBigDecimal(9, project.getInitialEstimatedBudget());

        ps.setBigDecimal(10, project.getAdjustedBudget());

        ps.setString(11, project.getBudgetCurrency());

        ps.setString(12, project.getStatus());

        ps.setInt(13, project.getProjectId());

        return ps.executeUpdate() == 1;
    }
}
public boolean hasConceptNote(int projectId)
        throws SQLException {

    String sql = "SELECT EXISTS ("
            + "SELECT 1 FROM public.conceptnote "
            + "WHERE projectid = ?)";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, projectId);

        try (ResultSet rs = ps.executeQuery()) {

            return rs.next() && rs.getBoolean(1);
        }
    }
}
}
