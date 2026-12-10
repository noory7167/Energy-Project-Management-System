package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Funding;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.Organization;
import javax.persistence.*;
import java.util.List;
import java.sql.SQLException;

public class FundingDAO {

    public List<Funding> getAllFunding() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                "SELECT f FROM Funding f "
                + "JOIN FETCH f.project "
                + "JOIN FETCH f.organization "
                + "ORDER BY f.fundingId DESC",
                Funding.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Project> getAvailableProjects() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                "SELECT p FROM Project p "
                + "WHERE NOT EXISTS "
                + "(SELECT f FROM Funding f "
                + "WHERE f.project = p) "
                + "ORDER BY p.projectName",
                Project.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Organization> getDonors() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createNamedQuery(
                "Organization.findDonors",
                Organization.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public void addFunding(Funding funding)
            throws SQLException {

        saveFunding(funding, true);
    }

    public void updateFunding(Funding funding)
            throws SQLException {

        saveFunding(funding, false);
    }

    private void saveFunding(Funding funding,
            boolean isNew) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            if (isNew) {
                em.persist(funding);
            } else {
                em.merge(funding);
            }

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw new SQLException(
                "Unable to save funding.", e
            );

        } finally {
            em.close();
        }
    }

    public void deleteFunding(int fundingId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Funding funding = em.find(
                Funding.class, fundingId
            );

            if (funding != null) {
                em.remove(funding);
            }

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw new SQLException(
                "Unable to delete funding.", e
            );

        } finally {
            em.close();
        }
    }
    public Funding getFundingByProjectId(int projectId) {

    EntityManager em = JPAUtil.getEntityManager();

    try {

        List<Funding> results = em.createQuery(
                "SELECT f FROM Funding f "
                + "JOIN FETCH f.project "
                + "JOIN FETCH f.organization "
                + "WHERE f.project.projectId = :projectId",
                Funding.class
        )
        .setParameter("projectId", projectId)
        .getResultList();

        return results.isEmpty()
                ? null
                : results.get(0);

    } finally {

        em.close();
    }
}
}