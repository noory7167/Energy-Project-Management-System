
package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.Funding;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import javax.persistence.TypedQuery;

import java.sql.SQLException;
import java.util.List;

public class ReportsDAO {

    // Get projects according to selected filters

    public List<Project> getFilteredProjects(
            String area,
            String sector,
            String status) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Project p "
                    + "WHERE (:area IS NULL OR p.area = :area) "
                    + "AND (:sector IS NULL OR p.projectType = :sector) "
                    + "AND (:status IS NULL OR p.status = :status) "
                    + "ORDER BY p.projectId DESC";

            TypedQuery<Project> query =
                    em.createQuery(jpql, Project.class);

            query.setParameter("area",
                    normalizeFilter(area, "All Areas"));

            query.setParameter("sector",
                    normalizeFilter(sector, "All Sectors"));

            query.setParameter("status",
                    normalizeFilter(status, "All Statuses"));

            return query.getResultList();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load portfolio projects.", e);

        } finally {

            em.close();
        }
    }

    // Get funding records for filtered projects

    public List<Funding> getProjectFunding(
            List<Integer> projectIds) throws SQLException {

        if (projectIds == null || projectIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT f FROM Funding f "
                    + "JOIN FETCH f.project "
                    + "WHERE f.project.projectId IN :projectIds";

            TypedQuery<Funding> query =
                    em.createQuery(jpql, Funding.class);

            query.setParameter("projectIds", projectIds);

            return query.getResultList();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load funding information.", e);

        } finally {

            em.close();
        }
    }

    // Get available project areas

    public List<String> getAreas() throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createNamedQuery(
                    "Project.findAreas",
                    String.class
            ).getResultList();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load project areas.", e);

        } finally {

            em.close();
        }
    }

    // Get available energy sectors

    public List<String> getSectors() throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createNamedQuery(
                    "Project.findTypes",
                    String.class
            ).getResultList();

        } catch (PersistenceException e) {

            throw new SQLException(
                    "Unable to load energy sectors.", e);

        } finally {

            em.close();
        }
    }

    // Convert default filter values to null

    private String normalizeFilter(
            String value, String defaultValue) {

        if (value == null
                || value.trim().isEmpty()
                || value.equals(defaultValue)) {

            return null;
        }

        return value;
    }
}
