
package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.ProjectActivity;
import com.energy.pmu.models.AppUser;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import java.sql.SQLException;
import java.util.List;

public class ActivityDAO {

    // Get all project activities

    public List<ProjectActivity> getAllActivities()
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT a FROM ProjectActivity a "
                    + "JOIN FETCH a.project "
                    + "JOIN FETCH a.user "
                    + "ORDER BY a.activityDate DESC NULLS LAST, "
                    + "a.activityId DESC",
                    ProjectActivity.class
            ).getResultList();

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load activities.", e);

        } finally {

            em.close();
        }
    }

    // Get activities for a specific project

    public List<ProjectActivity> getActivitiesByProjectId(
            int projectId) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT a FROM ProjectActivity a "
                    + "JOIN FETCH a.project "
                    + "JOIN FETCH a.user "
                    + "WHERE a.project.projectId = :projectId "
                    + "ORDER BY a.activityDate DESC NULLS LAST, "
                    + "a.activityId DESC",
                    ProjectActivity.class
            )
                    .setParameter("projectId", projectId)
                    .getResultList();

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load project activities.", e);

        } finally {

            em.close();
        }
    }

    // Find an activity by ID

    public ProjectActivity getActivityById(int activityId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            List<ProjectActivity> results = em.createQuery(
                    "SELECT a FROM ProjectActivity a "
                    + "JOIN FETCH a.project "
                    + "JOIN FETCH a.user "
                    + "WHERE a.activityId = :id",
                    ProjectActivity.class
            )
                    .setParameter("id", activityId)
                    .getResultList();

            return results.isEmpty()
                    ? null : results.get(0);

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to find activity.", e);

        } finally {

            em.close();
        }
    }

    // Get available projects

    public List<Project> getProjects()
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT p FROM Project p "
                    + "ORDER BY p.projectName",
                    Project.class
            ).getResultList();

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load projects.", e);

        } finally {

            em.close();
        }
    }

    // Get application user by ID

    public AppUser getUserById(int userId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.find(AppUser.class, userId);

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to find user.", e);

        } finally {

            em.close();
        }
    }

    // Add new activity

    public void addActivity(ProjectActivity activity)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction =
                em.getTransaction();

        try {

            transaction.begin();

            em.persist(activity);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to add activity: "
                    + e.getMessage(), e);

        } finally {

            em.close();
        }
    }

    // Update existing activity

    public void updateActivity(ProjectActivity activity)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction =
                em.getTransaction();

        try {

            transaction.begin();

            ProjectActivity existing = em.find(
                    ProjectActivity.class,
                    activity.getActivityId()
            );

            if (existing == null) {

                throw new SQLException(
                        "Activity not found.");
            }

            em.merge(activity);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to update activity: "
                    + e.getMessage(), e);

        } finally {

            em.close();
        }
    }

    // Delete activity

    public void deleteActivity(int activityId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction =
                em.getTransaction();

        try {

            transaction.begin();

            ProjectActivity activity = em.find(
                    ProjectActivity.class,
                    activityId
            );

            if (activity == null) {

                throw new SQLException(
                        "Activity not found.");
            }

            em.remove(activity);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to delete activity: "
                    + e.getMessage(), e);

        } finally {

            em.close();
        }
    }
}
