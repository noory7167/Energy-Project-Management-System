
package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Organization;
import com.energy.pmu.models.Project;
import com.energy.pmu.models.ProjectBeneficiary;
import com.energy.pmu.models.ProjectBeneficiaryId;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import java.sql.SQLException;
import java.util.List;

public class BeneficiaryDAO {

    // Get beneficiaries associated with a project

    public List<Organization> getProjectBeneficiaries(
            int projectId) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT b.organization "
                    + "FROM ProjectBeneficiary b "
                    + "WHERE b.project.projectId = :projectId "
                    + "ORDER BY b.organization.organizationName",
                    Organization.class)
                    .setParameter("projectId", projectId)
                    .getResultList();

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load beneficiaries.", e);

        } finally {

            em.close();
        }
    }

    // Get eligible organizations not already associated

    public List<Organization> getAvailableBeneficiaries(
            int projectId) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT o FROM Organization o "
                    + "WHERE o.beneficiary = true "
                    + "AND o.orgId NOT IN ("
                    + "SELECT b.organization.orgId "
                    + "FROM ProjectBeneficiary b "
                    + "WHERE b.project.projectId = :projectId) "
                    + "ORDER BY o.organizationName",
                    Organization.class)
                    .setParameter("projectId", projectId)
                    .getResultList();

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load available beneficiaries.", e);

        } finally {

            em.close();
        }
    }

    // Associate a beneficiary with a project

    public void addBeneficiary(
            int projectId, int orgId) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            Project project = em.find(
                    Project.class, projectId);

            Organization organization = em.find(
                    Organization.class, orgId);

            if (project == null) {

                throw new IllegalArgumentException(
                        "Project not found.");
            }

            if (organization == null
                    || !organization.isBeneficiary()) {

                throw new IllegalArgumentException(
                        "Invalid beneficiary organization.");
            }

            ProjectBeneficiaryId id =
                    new ProjectBeneficiaryId(
                            projectId, orgId);

            if (em.find(ProjectBeneficiary.class, id)
                    != null) {

                throw new IllegalArgumentException(
                        "This beneficiary is already associated.");
            }

            ProjectBeneficiary beneficiary =
                    new ProjectBeneficiary(
                            project, organization);

            em.persist(beneficiary);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {

                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to add beneficiary: "
                    + e.getMessage(), e);

        } finally {

            em.close();
        }
    }

    // Remove the association, not the organization

    public void removeBeneficiary(
            int projectId, int orgId) throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            ProjectBeneficiaryId id =
                    new ProjectBeneficiaryId(
                            projectId, orgId);

            ProjectBeneficiary beneficiary =
                    em.find(ProjectBeneficiary.class, id);

            if (beneficiary == null) {

                throw new IllegalArgumentException(
                        "Beneficiary association not found.");
            }

            em.remove(beneficiary);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {

                transaction.rollback();
            }

            throw new SQLException(
                    "Unable to remove beneficiary: "
                    + e.getMessage(), e);

        } finally {

            em.close();
        }
    }
}
