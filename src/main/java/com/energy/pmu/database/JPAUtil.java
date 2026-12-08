package com.energy.pmu.database;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class JPAUtil {

    private static final EntityManagerFactory emf;

    static {
        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "javax.persistence.jdbc.password",
                System.getenv("DB_PASSWORD")
        );

        emf = Persistence.createEntityManagerFactory(
                "EnergyPMU", properties
        );
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public static void close() {
        if (emf.isOpen()) {
            emf.close();
        }
    }
}