
package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.Tender;
import javax.persistence.*;
import java.sql.SQLException;
import java.util.List;

public class TenderDAO {

    public List<Tender> getAllTenders() throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT t FROM Tender t "
                    + "JOIN FETCH t.project "
                    + "ORDER BY t.tenderId DESC",
                    Tender.class
            ).getResultList();

        } catch (Exception e) {
            throw new SQLException("Failed to load tenders.", e);

        } finally {
            em.close();
        }
    }

    public Tender getTenderById(int tenderId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Tender.class, tenderId);

        } catch (Exception e) {
            throw new SQLException("Failed to load tender.", e);

        } finally {
            em.close();
        }
    }

    public Tender getTenderByProjectId(int projectId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<Tender> results = em.createQuery(
                    "SELECT t FROM Tender t "
                    + "JOIN FETCH t.project "
                    + "WHERE t.project.projectId = :projectId",
                    Tender.class
            ).setParameter("projectId", projectId)
             .getResultList();

            return results.isEmpty() ? null : results.get(0);

        } catch (Exception e) {
            throw new SQLException("Failed to load project tender.", e);

        } finally {
            em.close();
        }
    }

    public List<Project> getAvailableProjects()
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT p FROM Project p "
                    + "WHERE NOT EXISTS "
                    + "(SELECT t FROM Tender t WHERE t.project = p) "
                    + "ORDER BY p.projectName",
                    Project.class
            ).getResultList();

        } catch (Exception e) {
            throw new SQLException("Failed to load available projects.", e);

        } finally {
            em.close();
        }
    }

    public void addTender(Tender tender)
            throws SQLException {

        saveTender(tender, true);
    }

    public void updateTender(Tender tender)
            throws SQLException {

        saveTender(tender, false);
    }

    private void saveTender(Tender tender, boolean isNew)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            if (isNew) {

                Long count = em.createQuery(
                        "SELECT COUNT(t) FROM Tender t "
                        + "WHERE t.project = :project",
                        Long.class
                ).setParameter("project", tender.getProject())
                 .getSingleResult();

                if (count > 0) {
                    throw new SQLException(
                            "This project already has a tender."
                    );
                }

                em.persist(tender);

            } else {

                Tender existing = em.find(
                        Tender.class,
                        tender.getTenderId(),
                        LockModeType.PESSIMISTIC_WRITE
                );

                if (existing == null) {
                    throw new SQLException("Tender not found.");
                }

                if (existing.getProject().getProjectId()
                        != tender.getProject().getProjectId()) {
                    throw new SQLException(
                            "The project of an existing tender cannot be changed."
                    );
                }

                em.merge(tender);
            }

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            if (e instanceof SQLException) {
                throw (SQLException) e;
            }

            throw new SQLException("Failed to save tender.", e);

        } finally {
            em.close();
        }
    }

    public long getOfferCount(int tenderId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT COUNT(o) FROM TenderOffer o "
                    + "WHERE o.tender.tenderId = :tenderId",
                    Long.class
            ).setParameter("tenderId", tenderId)
             .getSingleResult();

        } catch (Exception e) {
            throw new SQLException("Failed to count tender offers.", e);

        } finally {
            em.close();
        }
    }

    public void deleteTender(int tenderId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Tender tender = em.find(
                    Tender.class,
                    tenderId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (tender == null) {
                throw new SQLException("Tender not found.");
            }

            Long count = em.createQuery(
                    "SELECT COUNT(o) FROM TenderOffer o "
                    + "WHERE o.tender.tenderId = :tenderId",
                    Long.class
            ).setParameter("tenderId", tenderId)
             .getSingleResult();

            if (count > 0) {
                throw new SQLException(
                        "Cannot delete a tender with existing offers."
                );
            }

            em.remove(tender);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            if (e instanceof SQLException) {
                throw (SQLException) e;
            }

            throw new SQLException("Failed to delete tender.", e);

        } finally {
            em.close();
        }
    }
}
