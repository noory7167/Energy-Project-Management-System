
package com.energy.pmu.dao;

import com.energy.pmu.database.JPAUtil;
import com.energy.pmu.models.Organization;
import com.energy.pmu.models.Tender;
import com.energy.pmu.models.TenderOffer;
import javax.persistence.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TenderOfferDAO {

    public List<TenderOffer> getOffersByTenderId(int tenderId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT o FROM TenderOffer o "
                    + "JOIN FETCH o.organization "
                    + "JOIN FETCH o.tender "
                    + "WHERE o.tender.tenderId = :tenderId "
                    + "ORDER BY o.selected DESC, o.offerId DESC",
                    TenderOffer.class
            ).setParameter("tenderId", tenderId)
             .getResultList();

        } catch (Exception e) {
            throw new SQLException("Failed to load tender offers.", e);

        } finally {
            em.close();
        }
    }

    public TenderOffer getOfferById(int offerId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(TenderOffer.class, offerId);

        } catch (Exception e) {
            throw new SQLException("Failed to load offer.", e);

        } finally {
            em.close();
        }
    }

    public List<Organization> getContractors()
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT o FROM Organization o "
                    + "WHERE o.contractor = true "
                    + "ORDER BY o.organizationName",
                    Organization.class
            ).getResultList();

        } catch (Exception e) {
            throw new SQLException("Failed to load contractors.", e);

        } finally {
            em.close();
        }
    }

    public void addOffer(TenderOffer offer)
            throws SQLException {

        saveOffer(offer, true);
    }

    public void updateOffer(TenderOffer offer)
            throws SQLException {

        saveOffer(offer, false);
    }

    private void saveOffer(TenderOffer offer, boolean isNew)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Tender tender = em.find(
                    Tender.class,
                    offer.getTender().getTenderId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (tender == null) {
                throw new SQLException("Tender not found.");
            }

            Organization contractor = em.find(
                    Organization.class,
                    offer.getOrganization().getOrgId()
            );

            if (contractor == null || !contractor.isContractor()) {
                throw new SQLException(
                        "The selected organization is not a contractor."
                );
            }

            if (offer.isSelected()) {
                throw new SQLException(
                        "Use Award Contract to select the winning offer."
                );
            }

            if (offer.getOfferAmount() != null
                    && offer.getOfferAmount().signum() < 0) {

                throw new SQLException(
                        "Offer amount cannot be negative."
                );
            }

            if (isNew) {

                em.persist(offer);

            } else {

                TenderOffer existing = em.find(
                        TenderOffer.class,
                        offer.getOfferId(),
                        LockModeType.PESSIMISTIC_WRITE
                );

                if (existing == null) {
                    throw new SQLException("Offer not found.");
                }

                if (existing.isSelected()) {
                    throw new SQLException(
                            "The winning offer cannot be edited directly."
                    );
                }

                if (existing.getTender().getTenderId()
                        != offer.getTender().getTenderId()) {

                    throw new SQLException(
                            "The tender of an existing offer cannot be changed."
                    );
                }

                em.merge(offer);
            }

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            if (e instanceof SQLException) {
                throw (SQLException) e;
            }

            throw new SQLException("Failed to save offer.", e);

        } finally {
            em.close();
        }
    }

    public TenderOffer getSelectedOffer(int tenderId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<TenderOffer> offers = em.createQuery(
                    "SELECT o FROM TenderOffer o "
                    + "JOIN FETCH o.organization "
                    + "JOIN FETCH o.tender "
                    + "WHERE o.tender.tenderId = :tenderId "
                    + "AND o.selected = true",
                    TenderOffer.class
            ).setParameter("tenderId", tenderId)
             .getResultList();

            return offers.isEmpty() ? null : offers.get(0);

        } catch (Exception e) {
            throw new SQLException("Failed to load selected offer.", e);

        } finally {
            em.close();
        }
    }

    public void selectWinningOffer(int tenderId, int offerId)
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

            TenderOffer offer = em.find(
                    TenderOffer.class,
                    offerId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (offer == null) {
                throw new SQLException("Offer not found.");
            }

            if (offer.getTender().getTenderId() != tenderId) {
                throw new SQLException(
                        "This offer does not belong to the selected tender."
                );
            }

            if (offer.getOfferAmount() == null
                    || offer.getCurrency() == null
                    || offer.getCurrency().trim().isEmpty()) {

                throw new SQLException(
                        "The offer must have an amount and currency."
                );
            }

            if (tender.getContractSigningDate() != null
                    || tender.getContractClosureDate() != null) {

                throw new SQLException(
                        "Cannot change the winning offer after contract signing or closure."
                );
            }

            // Clear the previous selection.

            em.createQuery(
                    "UPDATE TenderOffer o "
                    + "SET o.selected = false "
                    + "WHERE o.tender.tenderId = :tenderId "
                    + "AND o.selected = true"
            ).setParameter("tenderId", tenderId)
             .executeUpdate();

            // Select the winning offer.

            em.createQuery(
                    "UPDATE TenderOffer o "
                    + "SET o.selected = true "
                    + "WHERE o.offerId = :offerId"
            ).setParameter("offerId", offerId)
             .executeUpdate();

            // Update the tender information.

            em.createQuery(
                    "UPDATE Tender t "
                    + "SET t.tenderStatus = :status, "
                    + "t.contractedAmount = :amount, "
                    + "t.decisionDate = :decisionDate "
                    + "WHERE t.tenderId = :tenderId"
            ).setParameter("status", "Awarded")
             .setParameter("amount", offer.getOfferAmount())
             .setParameter("decisionDate", LocalDate.now())
             .setParameter("tenderId", tenderId)
             .executeUpdate();

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            if (e instanceof SQLException) {
                throw (SQLException) e;
            }

            throw new SQLException(
                    "Failed to select the winning offer.", e
            );

        } finally {
            em.close();
        }
    }

    public void deleteOffer(int offerId)
            throws SQLException {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            TenderOffer offer = em.find(
                    TenderOffer.class,
                    offerId
            );

            if (offer == null) {
                throw new SQLException("Offer not found.");
            }

            em.find(
                    Tender.class,
                    offer.getTender().getTenderId(),
                    LockModeType.PESSIMISTIC_WRITE
            );

            em.refresh(offer, LockModeType.PESSIMISTIC_WRITE);

            if (offer.isSelected()) {
                throw new SQLException(
                        "The winning offer cannot be deleted."
                );
            }

            em.remove(offer);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            if (e instanceof SQLException) {
                throw (SQLException) e;
            }

            throw new SQLException("Failed to delete offer.", e);

        } finally {
            em.close();
        }
    }
}
