package com.cesur.ciro.service;

import com.cesur.ciro.models.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import com.cesur.ciro.models.Visita;

import java.math.BigDecimal;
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

    // H8 moverVisita
    public void moverVisita(int visitaId, int mascotaDestinoId) {

        Session session = sessionFactory.getCurrentSession();

        Transaction tx = session.beginTransaction();

        try {

            Visita visita = session.find(
                    Visita.class, visitaId
            );

            if (visita == null) {
                throw new IllegalArgumentException(
                        "La visita no existe"
                );
            }

            Mascota mascotaDestino = session.find(
                    Mascota.class, mascotaDestinoId
            );

            if (mascotaDestino == null) {
                throw new IllegalArgumentException(
                        "La mascota de destino no existe"
                );
            }

            Mascota mascotaOrigen = visita.getMascota();

            if (!mascotaOrigen.getId().equals(
                    mascotaDestino.getId())) {

                mascotaOrigen.removeVisita(visita);

                mascotaDestino.addVisita(visita);
            }

            tx.commit();

        } catch (Exception e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;
        }
    }

    // H9 visitasCaras
    public List<Visita> visitasCaras(BigDecimal importeMinimo) {

        Session session = sessionFactory.getCurrentSession();

        Transaction tx = session.beginTransaction();

        try {

            String hql = """
                SELECT v
                FROM Visita v
                JOIN FETCH v.mascota
                WHERE v.importe > :minimo
                ORDER BY v.importe DESC
                """;

            List<Visita> visitas = session
                    .createQuery(hql, Visita.class)
                    .setParameter("minimo", importeMinimo)
                    .getResultList();

            tx.commit();

            return visitas;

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