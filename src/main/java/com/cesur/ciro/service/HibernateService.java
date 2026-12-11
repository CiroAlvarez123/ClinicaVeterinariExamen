package com.cesur.ciro.service;

import com.cesur.ciro.models.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateService {

    private final SessionFactory sessionFactory;

    public HibernateService() {

        sessionFactory = new Configuration()
                .configure()
                .buildSessionFactory();
    }

    // H6 guardarMascotaConVisitas
    public void guardarMascotaConVisitas(Mascota mascota) {

        Session session = sessionFactory.getCurrentSession();

        Transaction tx = session.beginTransaction();

        try {

            session.persist(mascota);

            tx.commit();

        } catch (Exception e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;
        }
    }

    public void cerrar() {

        sessionFactory.close();
    }
}