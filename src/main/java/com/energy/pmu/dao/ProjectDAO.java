

package com.energy.pmu.dao;

import com.energy.pmu.models.ProjectSummary;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.FundingSummary;
import com.energy.pmu.database.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.persistence.EntityTransaction;
import com.energy.pmu.models.Funding;
public class ProjectDAO {

    public List<ProjectSummary> getAllProjects()
        throws SQLException {

    EntityManager em = null;

    List<ProjectSummary> projects = new ArrayList<>();

    try {

        em = JPAUtil.getEntityManager();

        List<Project> results = em.createNamedQuery(
                "Project.findAll", Project.class)
                .getResultList();

        List<Integer> fundingGapIds = em.createQuery(
                "SELECT f.project.projectId FROM Funding f "
                + "WHERE f.fundingStatus = 'Approved' "
                + "AND f.currency = f.project.budgetCurrency "
                + "AND COALESCE(f.project.adjustedBudget, "
                + "f.project.initialEstimatedBudget) "
                + "> f.fundingAmount "
                + "AND f.project.status NOT IN "
                + "('Closed', 'Cancelled', 'Rejected')",
                Integer.class
        ).getResultList();

        for (Project project : results) {

            BigDecimal budget = project.getEffectiveBudget();

            String formattedBudget = "N/A";

            if (budget != null) {

                formattedBudget = String.format(
                        java.util.Locale.US,
                        "%,.2f", budget
                );

                if (project.getBudgetCurrency() != null) {
                    formattedBudget += " "
                            + project.getBudgetCurrency();
                }
            }

            ProjectSummary summary = new ProjectSummary(
                    project.getProjectId(),
                    project.getReference(),
                    project.getProjectName(),
                    project.getArea(),
                    formattedBudget,
                    project.getStatus(),
                    project.getProjectType(),
                    project.getExpectedCompletionDate()
            );

            summary.setFundingGap(
                    fundingGapIds.contains(
                            project.getProjectId())
            );

            projects.add(summary);
        }

        return projects;

    } catch (PersistenceException e) {

        throw new SQLException(
                "Unable to load projects.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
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

    EntityManager em = null;
    EntityTransaction transaction = null;

    try {

        em = JPAUtil.getEntityManager();

        transaction = em.getTransaction();
        transaction.begin();

        Project project = new Project(
                0,
                reference,
                name,
                type,
                area,
                description,
                startDate,
                expectedDate,
                null,
                budget,
                null,
                currency,
                "Registered"
        );

        em.persist(project);

        transaction.commit();

        return true;

    } catch (PersistenceException e) {

        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }

        throw new SQLException("Unable to create project.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}
public List<String> getProjectTypes() throws SQLException {

    EntityManager em = null;

    try {

        em = JPAUtil.getEntityManager();

        return em.createNamedQuery(
                "Project.findTypes", String.class
        ).getResultList();

    } catch (PersistenceException e) {

        throw new SQLException("Unable to load project types.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}
public List<String> getProjectAreas() throws SQLException {

    EntityManager em = null;

    try {

        em = JPAUtil.getEntityManager();

        return em.createNamedQuery(
                "Project.findAreas", String.class
        ).getResultList();

    } catch (PersistenceException e) {

        throw new SQLException("Unable to load project areas.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}
public Project getProjectById(int projectId)
        throws SQLException {

    EntityManager em = null;

    try {

        em = JPAUtil.getEntityManager();

        return em.find(Project.class, projectId);

    } catch (PersistenceException e) {

        throw new SQLException("Unable to load project.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}

public FundingSummary getProjectFunding(int projectId)
        throws SQLException {

    EntityManager em = null;

    try {

        em = JPAUtil.getEntityManager();

        List<Funding> results = em.createNamedQuery(
                "Funding.findByProject", Funding.class)
                .setParameter("projectId", projectId)
                .getResultList();

        if (results.isEmpty()) {
            return null;
        }

        Funding funding = results.get(0);

        return new FundingSummary(
                funding.getFundingAmount(),
                funding.getDisbursedAmount(),
                funding.getCurrency(),
                funding.getFundingStatus()
        );

    } catch (PersistenceException e) {

        throw new SQLException(
                "Unable to load project funding.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}

public boolean updateProject(Project project)
        throws SQLException {

    EntityManager em = null;
    EntityTransaction transaction = null;

    try {

        em = JPAUtil.getEntityManager();

        transaction = em.getTransaction();
        transaction.begin();

        Project existingProject = em.find(
                Project.class,
                project.getProjectId()
        );

        if (existingProject == null) {
            transaction.rollback();
            return false;
        }

        em.merge(project);

        transaction.commit();

        return true;

    } catch (PersistenceException e) {

        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }

        throw new SQLException("Unable to update project.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}
public boolean hasConceptNote(int projectId)
        throws SQLException {

    EntityManager em = null;

    try {

        em = JPAUtil.getEntityManager();

        Long count = em.createQuery(
                "SELECT COUNT(c) FROM ConceptNote c "
                + "WHERE c.project.projectId = :projectId",
                Long.class
        )
        .setParameter("projectId", projectId)
        .getSingleResult();

        return count > 0;

    } catch (PersistenceException e) {

        throw new SQLException(
                "Unable to check project concept note.", e);

    } finally {

        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}
}
