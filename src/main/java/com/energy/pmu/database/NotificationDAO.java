
package com.energy.pmu.database;

import com.energy.pmu.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public List<Notification> getNotifications()
            throws SQLException {

        List<Notification> notifications =
                new ArrayList<>();

        String sql = String.join("\n",

            "SELECT * FROM (",

            // 1. Project completion

            "SELECT",
            "'P-' || p.projectid AS notification_id,",
            "p.projectid, p.projectname,",
            "'Project' AS category,",
            "'Project completion deadline' AS title,",
            "p.expectedcompletiondate AS due_date",

            "FROM public.project p",

            "WHERE p.actualcompletiondate IS NULL",
            "AND p.projectstatus NOT IN",
            "('Closed', 'Cancelled', 'Rejected')",

            "UNION ALL",

            // 2. Tender submission

            "SELECT",
            "'T-S-' || t.tenderid,",
            "p.projectid, p.projectname,",
            "'Tender',",
            "'Tender submission: ' || t.tendertitle,",
            "t.submissiondeadline",

            "FROM public.tender t",

            "JOIN public.project p",
            "ON p.projectid = t.projectid",

            "WHERE t.tenderstatus = 'Published'",
            "AND p.projectstatus NOT IN",
            "('Closed', 'Cancelled', 'Rejected')",

            "UNION ALL",

            // 3. Tender evaluation

            "SELECT",
            "'T-E-' || t.tenderid,",
            "p.projectid, p.projectname,",
            "'Tender',",
            "'Tender evaluation: ' || t.tendertitle,",
            "t.evaluationdate",

            "FROM public.tender t",

            "JOIN public.project p",
            "ON p.projectid = t.projectid",

            "WHERE t.tenderstatus = 'Under Evaluation'",
            "AND p.projectstatus NOT IN",
            "('Closed', 'Cancelled', 'Rejected')",

            "UNION ALL",

            // 4. Funding disbursement

            "SELECT",
            "'F-' || f.fundingid,",
            "p.projectid, p.projectname,",
            "'Funding',",
            "'Expected funding disbursement',",
            "f.expecteddisbursementuntil",

            "FROM public.funding f",

            "JOIN public.project p",
            "ON p.projectid = f.projectid",

            "WHERE f.fundingstatus = 'Approved'",
            "AND f.expecteddisbursementamount > 0",

            "AND p.projectstatus NOT IN",
            "('Closed', 'Cancelled', 'Rejected')",

            "AND (f.committedamount IS NULL",
            "OR COALESCE(f.disbursedamount, 0)",
            "< f.committedamount)",

            "UNION ALL",

            // 5. Project activities

            "SELECT",
            "'A-' || a.activityid,",
            "p.projectid, p.projectname,",
            "'Activity',",
            "a.activityname,",
            "a.activitydate",

            "FROM public.projectactivity a",

            "JOIN public.project p",
            "ON p.projectid = a.projectid",

            "WHERE a.activitystatus = 'In Progress'",

            "AND p.projectstatus NOT IN",
            "('Closed', 'Cancelled', 'Rejected')",

            ") AS alerts",

            "WHERE due_date IS NOT NULL",
            "AND due_date <= CURRENT_DATE + 30",

            "ORDER BY due_date ASC"
        );

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql);

             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String id =
                        rs.getString("notification_id")
                        + "-"
                        + rs.getDate("due_date").toString();

                notifications.add(
                    new Notification(
                        id,
                        rs.getInt("projectid"),
                        rs.getString("projectname"),
                        rs.getString("category"),
                        rs.getString("title"),
                        rs.getDate("due_date").toLocalDate()
                    )
                );
            }

        } catch (SQLException e) {

            System.err.println("Notification SQL:");
            System.err.println(sql);

            throw e;
        }

        return notifications;
    }
}
