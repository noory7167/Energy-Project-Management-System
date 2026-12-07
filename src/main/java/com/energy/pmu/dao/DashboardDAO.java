package com.energy.pmu.dao;

import com.energy.pmu.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.LinkedHashMap;
import com.energy.pmu.models.ProjectSummary;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class DashboardDAO {

    public int getTotalProjects() throws SQLException {

        String sql = "SELECT COUNT(*) FROM public.project";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }
    public int getActiveProjects() throws SQLException {
    String sql = "SELECT COUNT(*) FROM public.project "
            + "WHERE projectstatus NOT IN "
            + "('Closed', 'Rejected', 'Cancelled')";

    return getCount(sql);
}

public int getCompletedProjects() throws SQLException {
    String sql = "SELECT COUNT(*) FROM public.project "
            + "WHERE projectstatus = 'Closed'";

    return getCount(sql);
}

private int getCount(String sql) throws SQLException {
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    }

    return 0;
}
public int getPendingTenders() throws SQLException {
    String sql = "SELECT COUNT(*) FROM public.tender "
            + "WHERE tenderstatus IN "
            + "('Preparation', 'Published', 'Under Evaluation')";

    return getCount(sql);
}
public Map<String, Integer> getProjectStatusCounts()
        throws SQLException {

    Map<String, Integer> counts = new LinkedHashMap<>();

    counts.put("Planning", 0);
    counts.put("Funding", 0);
    counts.put("Tendering", 0);
    counts.put("Execution", 0);
    counts.put("Closed", 0);
    counts.put("Inactive", 0);

    String sql = "SELECT CASE "
        + "WHEN projectstatus IN ('Registered', "
        + "'Concept Note Preparation', 'Technical Screening') "
        + "THEN 'Planning' "
        + "WHEN projectstatus IN ('Submitted to Funder', "
        + "'Funding Approved') THEN 'Funding' "
        + "WHEN projectstatus IN ('Tendering', "
        + "'Contractor Selected') THEN 'Tendering' "
        + "WHEN projectstatus IN ('Implementation', "
        + "'Ready for Handover') THEN 'Execution' "
        + "WHEN projectstatus = 'Closed' THEN 'Closed' "
        + "ELSE 'Inactive' END AS category, "
        + "COUNT(*) AS total "
        + "FROM public.project GROUP BY 1";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        while (rs.next()) {
            counts.put(
                rs.getString("category"),
                rs.getInt("total")
            );
        }
    }

    return counts;
}
public double getFundingPercentage(String currency)
        throws SQLException {

    String sql = "SELECT "
        + "SUM(disbursedamount) * 100.0 / "
        + "NULLIF(SUM(committedamount), 0) "
        + "AS percentage "
        + "FROM public.funding "
        + "WHERE fundingstatus = 'Approved' "
        + "AND currency = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, currency);

        try (ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                double percentage = rs.getDouble("percentage");

                if (!rs.wasNull()) {
                    return percentage;
                }
            }
        }
    }

    return Double.NaN;
}
public List<ProjectSummary> getRecentProjects()
        throws SQLException {

    List<ProjectSummary> projects = new ArrayList<>();

    String sql = "SELECT projectid, projectreferencenumber, "
            + "projectname, area, "
            + "COALESCE(adjustedbudget, initialestimatedbudget) AS budget, "
            + "budgetcurrency, projectstatus "
            + "FROM public.project "
            + "ORDER BY projectid DESC LIMIT 5";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        while (rs.next()) {

            BigDecimal amount = rs.getBigDecimal("budget");
            String currency = rs.getString("budgetcurrency");

            String budget = amount == null ? "N/A"
                    : String.format("%,.2f", amount)
                    + (currency == null ? "" : " " + currency);

            ProjectSummary project = new ProjectSummary(
                    rs.getInt("projectid"),
                    rs.getString("projectreferencenumber"),
                    rs.getString("projectname"),
                    rs.getString("area"),
                    budget,
                    rs.getString("projectstatus")
            );

            projects.add(project);
        }
    }

    return projects;
}
public int getOverdueProjects() throws SQLException {

    String sql = "SELECT COUNT(*) FROM public.project "
            + "WHERE expectedcompletiondate < CURRENT_DATE "
            + "AND projectstatus NOT IN "
            + "('Closed', 'Cancelled', 'Rejected')";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    }

    return 0;
}
public int getUpcomingTenderDeadlines() throws SQLException {

    String sql = "SELECT COUNT(*) FROM public.tender "
            + "WHERE tenderstatus = 'Published' "
            + "AND submissiondeadline BETWEEN CURRENT_DATE "
            + "AND CURRENT_DATE + 7";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    }

    return 0;
}
public int getFundingGaps() throws SQLException {

    String sql = "SELECT COUNT(*) "
            + "FROM public.project p "
            + "JOIN public.funding f "
            + "ON p.projectid = f.projectid "
            + "WHERE f.fundingstatus = 'Approved' "
            + "AND p.budgetcurrency = f.currency "
            + "AND COALESCE(p.adjustedbudget, "
            + "p.initialestimatedbudget) > f.fundingamount "
            + "AND p.projectstatus NOT IN "
            + "('Closed', 'Cancelled', 'Rejected')";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    }

    return 0;
}
}