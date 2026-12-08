package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.ProjectSummary;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;

import java.sql.SQLException;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class DashboardDAO {

    // Total Projects
    public int getTotalProjects() throws SQLException {

        return getCount(
                "SELECT COUNT(p) FROM Project p"
        );
    }

    // Active Projects
    public int getActiveProjects() throws SQLException {

        return getCount(
                "SELECT COUNT(p) FROM Project p "
                + "WHERE p.status NOT IN "
                + "('Closed', 'Rejected', 'Cancelled')"
        );
    }

    // Completed Projects
    public int getCompletedProjects() throws SQLException {

        return getCount(
                "SELECT COUNT(p) FROM Project p "
                + "WHERE p.status = 'Closed'"
        );
    }

    // Pending Tenders
    public int getPendingTenders() throws SQLException {

        return getCount(
                "SELECT COUNT(t) FROM Tender t "
                + "WHERE t.tenderStatus IN "
                + "('Preparation', 'Published', "
                + "'Under Evaluation')"
        );
    }

    // General Count Method
    private int getCount(String jpql)
            throws SQLException {

        EntityManager em = null;

        try {

            em = JPAUtil.getEntityManager();

            Long count = em.createQuery(
                    jpql, Long.class
            ).getSingleResult();

            return count.intValue();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to retrieve count.", e);

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    // Project Status Chart
    public Map<String, Integer> getProjectStatusCounts()
            throws SQLException {

        Map<String, Integer> counts =
                new LinkedHashMap<>();

        counts.put("Planning", 0);
        counts.put("Funding", 0);
        counts.put("Tendering", 0);
        counts.put("Execution", 0);
        counts.put("Closed", 0);
        counts.put("Inactive", 0);

        EntityManager em = null;

        try {

            em = JPAUtil.getEntityManager();

            List<Object[]> results = em.createQuery(
                    "SELECT p.status, COUNT(p) "
                    + "FROM Project p "
                    + "GROUP BY p.status",
                    Object[].class
            ).getResultList();

            for (Object[] row : results) {

                String status = (String) row[0];
                int total = ((Number) row[1]).intValue();

                String category;

                switch (status) {

                    case "Registered":
                    case "Concept Note Preparation":
                    case "Technical Screening":
                        category = "Planning";
                        break;

                    case "Submitted to Funder":
                    case "Funding Approved":
                        category = "Funding";
                        break;

                    case "Tendering":
                    case "Contractor Selected":
                        category = "Tendering";
                        break;

                    case "Implementation":
                    case "Ready for Handover":
                        category = "Execution";
                        break;

                    case "Closed":
                        category = "Closed";
                        break;

                    default:
                        category = "Inactive";
                        break;
                }

                counts.put(
                        category,
                        counts.get(category) + total
                );
            }

            return counts;

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load project status counts.", e);

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    // Funding Disbursement Percentage
    public double getFundingPercentage(String currency)
            throws SQLException {

        EntityManager em = null;

        try {

            em = JPAUtil.getEntityManager();

            Object[] result = em.createQuery(
                    "SELECT SUM(f.disbursedAmount), "
                    + "SUM(f.committedAmount) "
                    + "FROM Funding f "
                    + "WHERE f.fundingStatus = 'Approved' "
                    + "AND f.currency = :currency",
                    Object[].class
            )
            .setParameter("currency", currency)
            .getSingleResult();

            BigDecimal disbursed =
                    (BigDecimal) result[0];

            BigDecimal committed =
                    (BigDecimal) result[1];

            if (disbursed == null
                    || committed == null
                    || committed.signum() == 0) {

                return Double.NaN;
            }

            return disbursed
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            committed,
                            10,
                            RoundingMode.HALF_UP
                    )
                    .doubleValue();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to calculate funding percentage.", e);

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    // Recent Projects
    public List<ProjectSummary> getRecentProjects()
            throws SQLException {

        List<ProjectSummary> projects =
                new ArrayList<>();

        EntityManager em = null;

        try {

            em = JPAUtil.getEntityManager();

            List<Project> results = em.createNamedQuery(
                    "Project.findAll", Project.class
            )
            .setMaxResults(5)
            .getResultList();

            for (Project project : results) {

                BigDecimal amount =
                        project.getEffectiveBudget();

                String currency =
                        project.getBudgetCurrency();

                String budget = amount == null
                        ? "N/A"
                        : String.format(
                                Locale.US,
                                "%,.2f",
                                amount
                        )
                        + (currency == null
                                ? ""
                                : " " + currency);

                ProjectSummary summary =
                        new ProjectSummary(
                                project.getProjectId(),
                                project.getReference(),
                                project.getProjectName(),
                                project.getArea(),
                                budget,
                                project.getStatus()
                        );

                projects.add(summary);
            }

            return projects;

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load recent projects.", e);

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    // Overdue Projects
    public int getOverdueProjects()
            throws SQLException {

        return getCount(
                "SELECT COUNT(p) FROM Project p "
                + "WHERE p.expectedCompletionDate "
                + "< CURRENT_DATE "
                + "AND p.status NOT IN "
                + "('Closed', 'Cancelled', 'Rejected')"
        );
    }

    // Upcoming Tender Deadlines
    public int getUpcomingTenderDeadlines()
            throws SQLException {

        EntityManager em = null;

        try {

            em = JPAUtil.getEntityManager();

            LocalDate today = LocalDate.now();

            Long count = em.createQuery(
                    "SELECT COUNT(t) FROM Tender t "
                    + "WHERE t.tenderStatus = 'Published' "
                    + "AND t.submissionDeadline "
                    + "BETWEEN :startDate AND :endDate",
                    Long.class
            )
            .setParameter("startDate", today)
            .setParameter("endDate", today.plusDays(7))
            .getSingleResult();

            return count.intValue();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load upcoming deadlines.", e);

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    // Funding Gaps
    public int getFundingGaps()
            throws SQLException {

        return getCount(
                "SELECT COUNT(f) FROM Funding f "
                + "WHERE f.fundingStatus = 'Approved' "
                + "AND f.project.budgetCurrency = f.currency "
                + "AND COALESCE(f.project.adjustedBudget, "
                + "f.project.initialEstimatedBudget) "
                + "> f.fundingAmount "
                + "AND f.project.status NOT IN "
                + "('Closed', 'Cancelled', 'Rejected')"
        );
    }
}