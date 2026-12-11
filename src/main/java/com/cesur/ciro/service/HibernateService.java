package com.cesur.ciro.service;

import com.cesur.ciro.models.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.List;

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

    // H7 buscarFichaCompleta
    public Mascota buscarFichaCompleta(int id) {

        Session session = sessionFactory.getCurrentSession();

        Transaction tx = session.beginTransaction();

        try {

            String hql = """
                SELECT DISTINCT m
                FROM Mascota m
                LEFT JOIN FETCH m.visitas
                WHERE m.id = :id
                """;

            List<Mascota> resultado = session
                    .createQuery(hql, Mascota.class)
                    .setParameter("id", id)
                    .getResultList();

            Mascota mascota = null;

            if (!resultado.isEmpty()) {
                mascota = resultado.get(0);
            }

            tx.commit();

            return mascota;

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