
package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.ConceptNote;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.sql.SQLException;
import java.util.List;

public class ConceptNoteDAO {

    public ConceptNote getByProjectId(int projectId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            List<ConceptNote> notes = em.createQuery(
                    "SELECT c FROM ConceptNote c "
                    + "JOIN FETCH c.project "
                    + "WHERE c.project.projectId = :id",
                    ConceptNote.class
            )
                    .setParameter("id", projectId)
                    .getResultList();

            return notes.isEmpty() ? null : notes.get(0);

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load concept note.", e);

        } finally {

            em.close();
        }
    }

    public void addConceptNote(ConceptNote note)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            em.persist(note);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {

                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to create concept note.", e);

        } finally {

            em.close();
        }
    }

    public void updateConceptNote(ConceptNote note)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            ConceptNote existing = em.find(
                    ConceptNote.class,
                    note.getConceptNoteId()
            );

            if (existing == null) {

                throw new IllegalArgumentException(
                        "Concept note no longer exists.");
            }

            em.merge(note);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {

                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to update concept note.", e);

        } finally {

            em.close();
        }
    }

    public void deleteConceptNote(int noteId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            ConceptNote note = em.find(
                    ConceptNote.class, noteId);

            if (note != null) {

                em.remove(note);
            }

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {

                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to delete concept note.", e);

        } finally {

            em.close();
        }
    }
}
