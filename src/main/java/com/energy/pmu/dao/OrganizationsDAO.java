package com.energy.pmu.dao;

import com.energy.pmu.models.Organization;
import com.energy.pmu.database.JPAUtil;
import javax.persistence.*;
import java.sql.SQLException;
import java.util.*;

public class OrganizationsDAO {

    private List<Organization> query(String name)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createNamedQuery(
                    name, Organization.class)
                    .getResultList();

        } catch (Exception e) {
            throw new SQLException(
                    "Unable to load organizations.", e);
        } finally {
            em.close();
        }
    }

    public List<Organization> getAllOrganizations()
            throws SQLException {

        return query("Organization.findAll");
    }

    public List<Organization> getDonors()
            throws SQLException {

        return query("Organization.findDonors");
    }

    public List<Organization> getBeneficiaries()
            throws SQLException {

        return query("Organization.findBeneficiaries");
    }

    public List<Organization> getContractors()
            throws SQLException {

        return query("Organization.findContractors");
    }

    public Organization getOrganizationById(int id)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Organization.class, id);

        } catch (Exception e) {
            throw new SQLException(
                    "Unable to find organization.", e);
        } finally {
            em.close();
        }
    }

    public void addOrganization(Organization o)
            throws SQLException {

        save(o, true);
    }

    public void updateOrganization(Organization o)
            throws SQLException {

        save(o, false);
    }

    private void save(Organization o, boolean add)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            if (add) {
                em.persist(o);
            } else {

                if (em.find(Organization.class,
                        o.getOrgId()) == null) {

                    throw new SQLException(
                            "Organization not found.");
                }

                em.merge(o);
            }

            tx.commit();

        } catch (Exception e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw new SQLException(
                    "Unable to save organization. Check data and linked roles.",
                    e);

        } finally {
            em.close();
        }
    }

    // Linked projects using JPA Native Query

    private static final String LINKS =
            "SELECT p.projectid, p.projectname, 'Donor' "
            + "FROM public.project p "
            + "JOIN public.funding f "
            + "ON f.projectid = p.projectid "
            + "WHERE f.orgid = :id "

            + "UNION "

            + "SELECT p.projectid, p.projectname, 'Beneficiary' "
            + "FROM public.project p "
            + "JOIN public.projectbeneficiaries b "
            + "ON b.projectid = p.projectid "
            + "WHERE b.orgid = :id "

            + "UNION "

            + "SELECT p.projectid, p.projectname, 'Tender participant' "
            + "FROM public.project p "
            + "JOIN public.tender t "
            + "ON t.projectid = p.projectid "
            + "JOIN public.tenderoffer o "
            + "ON o.tenderid = t.tenderid "
            + "WHERE o.orgid = :id "

            + "ORDER BY 2, 3";

    @SuppressWarnings("unchecked")
    public List<Object[]> getLinkedProjects(int id)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createNativeQuery(LINKS)
                    .setParameter("id", id)
                    .getResultList();

        } catch (Exception e) {

            throw new SQLException(
                    "Unable to load linked projects.", e);

        } finally {
            em.close();
        }
    }

    // Safe deletion

    public void deleteOrganization(int id)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            Organization o = em.find(
                    Organization.class,
                    id,
                    LockModeType.PESSIMISTIC_WRITE);

            if (o == null) {

                throw new SQLException(
                        "Organization not found.");
            }

            if (!em.createNativeQuery(LINKS)
                    .setParameter("id", id)
                    .getResultList().isEmpty()) {

                throw new SQLException(
                        "Cannot delete: organization is linked to projects.");
            }

            em.remove(o);

            tx.commit();

        } catch (Exception e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            if (e instanceof SQLException) {
                throw (SQLException) e;
            }

            throw new SQLException(
                    "Unable to delete organization. Check linked records.",
                    e);

        } finally {
            em.close();
        }
    }
}