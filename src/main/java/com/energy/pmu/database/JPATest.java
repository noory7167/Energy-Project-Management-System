package com.energy.pmu.database;

import javax.persistence.EntityManager;
import com.energy.pmu.models.*;

public class JPATest {

    public static void testAllEntities() {

        testEntity(Project.class);
        testEntity(Organization.class);
        testEntity(Funding.class);
        testEntity(ConceptNote.class);
        testEntity(Tender.class);
        testEntity(TenderOffer.class);
        testEntity(AppUser.class);
        testEntity(ProjectActivity.class);
        testEntity(ProjectBeneficiary.class);
    }

    private static <T> void testEntity(Class<T> entityClass) {

        EntityManager em = null;
        String entityName = entityClass.getSimpleName();

        try {

            em = JPAUtil.getEntityManager();

            int count = em.createNamedQuery(
                    entityName + ".findAll",
                    entityClass
            ).getResultList().size();

            System.out.println(
                    "[SUCCESS] " + entityName
                    + " - Records: " + count
            );

        } catch (Exception e) {

            System.out.println(
                    "[FAILED] " + entityName
            );

            e.printStackTrace();

        } finally {

            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}