package com.cesur.ciro;

import com.cesur.ciro.models.Mascota;
import com.cesur.ciro.models.Visita;
import com.cesur.ciro.service.FicheroService;
import com.cesur.ciro.service.HibernateService;
import com.cesur.ciro.service.JDBCService;
import java.math.BigDecimal;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args)
            throws IOException, SQLException {

        FicheroService ficherosService =
                new FicheroService();




        //H1 leer Mascsotas
        List<FicheroService.MascotaJson> mascotas =
                ficherosService.leerMascotas(
                        "src/main/resources/mascotas.json"
                );

        System.out.println("H1: Mascotas leidas");

        for (var mascota : mascotas) {
            System.out.println(mascota);
        }

        System.out.println(
                "Total mascotas: " + mascotas.size()
        );


        // H2 generarAgenda

        ficherosService.generarAgenda(
                mascotas,
                "2026-05-18",
                "agenda.txt"
        );

        System.out.println("H2: Agenda generada");



        // H3 importarMascotas
        JDBCService jdbcService = new JDBCService(
                "jdbc:mysql://localhost:3307/veterinaria",
                "user",
                "pwd"
        );

        int primeraImportacion =
                jdbcService.importarMascotas(mascotas);

        System.out.println(
                "H3 Primera importacion: " + primeraImportacion
        );

        int segundaImportacion =
                jdbcService.importarMascotas(mascotas);

        System.out.println(
                "H3 Segunda importacion: " + segundaImportacion
        );

        // H4 registrarVisita

        jdbcService.registrarVisita(
                2,
                "2026-12-11",
                "Vacunacion",
                new BigDecimal("45.00")
        );

        System.out.println(
                "H4: Visita registrada correctamente"
        );


        // H5 facturacionPorMascota

        Map<Integer, BigDecimal> facturacion =
                jdbcService.facturacionPorMascota();

        System.out.println("H5: Facturacion por mascota");

        for (var entrada : facturacion.entrySet()) {

            System.out.println(
                    "Mascota ID: " + entrada.getKey()
                            + " - Total: " + entrada.getValue()
                            + " euros"
            );
        }

        // H6 guardarMascotaConVisitas

        HibernateService hibernateService =
                new HibernateService();

// Crear una mascota nueva

        Mascota mascotaNueva = new Mascota();

        mascotaNueva.setNombre("Rocky");
        mascotaNueva.setEspecie("Perro");

        mascotaNueva.setFechaNacimiento(
                LocalDate.parse("2022-03-15")
        );

        mascotaNueva.setNombreDueno("Pedro Garcia");
        mascotaNueva.setTelefonoDueno("666123456");

        mascotaNueva.setUltimaVisita(
                LocalDate.parse("2026-12-11")
        );

// Crear primera visita

        Visita visita1 = new Visita();

        visita1.setFecha(
                LocalDate.parse("2026-11-15")
        );

        visita1.setMotivo("Vacunacion");
        visita1.setImporte(new BigDecimal("45.00"));

// Crear segunda visita

        Visita visita2 = new Visita();

        visita2.setFecha(
                LocalDate.parse("2026-12-11")
        );

        visita2.setMotivo("Revision");
        visita2.setImporte(new BigDecimal("30.00"));

// Relacionar las visitas con la mascota

        mascotaNueva.addVisita(visita1);
        mascotaNueva.addVisita(visita2);

// Guardar mascota y visitas

        hibernateService.guardarMascotaConVisitas(
                mascotaNueva
        );

        System.out.println(
                "H6: Mascota guardada con ID: "
                        + mascotaNueva.getId()
        );

        System.out.println(
                "H6: Visitas guardadas: "
                        + mascotaNueva.getVisitas().size()
        );

        // H7 buscarFichaCompleta

        System.out.println("H7: Ficha completa de mascota");

        Mascota ficha = hibernateService.buscarFichaCompleta(
                mascotaNueva.getId()
        );

        if (ficha != null) {

            System.out.println("ID: " + ficha.getId());

            System.out.println("Nombre: " + ficha.getNombre());

            System.out.println("Especie: " + ficha.getEspecie());

            System.out.println(
                    "Fecha nacimiento: "
                            + ficha.getFechaNacimiento()
            );

            System.out.println(
                    "Dueno: " + ficha.getNombreDueno()
            );

            System.out.println(
                    "Telefono: " + ficha.getTelefonoDueno()
            );

            System.out.println(
                    "Ultima visita: " + ficha.getUltimaVisita()
            );

            System.out.println("Visitas:");

            for (Visita visita : ficha.getVisitas()) {

                System.out.println(
                        visita.getFecha()
                                + " - " + visita.getMotivo()
                                + " - " + visita.getImporte()
                                + " euros"
                );
            }

        } else {

            System.out.println("Mascota no encontrada");
        }


        // H8 moverVisita

        System.out.println("H8: Mover visita");

        // Obtener ID de la visita creada en H6

        int visitaId = visita1.getId();

        // Obtener ID de la mascota original

        int origenId = mascotaNueva.getId();

        // Mascota de destino

        int destinoId = 1;

        // Mostrar datos antes del traslado

        System.out.println("Visita ID: " + visitaId);

        System.out.println("Mascota origen ID: " + origenId);

        System.out.println("Mascota destino ID: " + destinoId);

        // Mover la visita

        hibernateService.moverVisita(visitaId, destinoId);

        // Recuperar las dos mascotas actualizadas

        Mascota origenActualizado =
                hibernateService.buscarFichaCompleta(origenId);

        Mascota destinoActualizado =
                hibernateService.buscarFichaCompleta(destinoId);

        // Comprobar mascota original

        System.out.println(
                "Mascota origen: "
                        + origenActualizado.getNombre()
        );

        System.out.println(
                "Visitas restantes: "
                        + origenActualizado.getVisitas().size()
        );

        for (Visita v : origenActualizado.getVisitas()) {

            System.out.println(
                    v.getId()
                            + " - " + v.getFecha()
                            + " - " + v.getMotivo()
                            + " - " + v.getImporte()
            );
        }

        // Comprobar mascota de destino

        System.out.println(
                "Mascota destino: "
                        + destinoActualizado.getNombre()
        );

        System.out.println(
                "Numero de visitas: "
                        + destinoActualizado.getVisitas().size()
        );

        for (Visita v : destinoActualizado.getVisitas()) {

            System.out.println(
                    v.getId()
                            + " - " + v.getFecha()
                            + " - " + v.getMotivo()
                            + " - " + v.getImporte()
            );
        }

        // H9 visitasCaras
        System.out.println("H9: Visitas superiores a 30 euros");

        List<Visita> visitasCaras =
                hibernateService.visitasCaras(
                        new BigDecimal("30.00")
                );

        for (Visita visita : visitasCaras) {

            System.out.println(
                    visita.getFecha()
                            + " - " + visita.getMotivo()
                            + " - " + visita.getImporte() + " euros"
                            + " - Mascota: "
                            + visita.getMascota().getNombre()
                            + " - Dueno: "
                            + visita.getMascota().getNombreDueno()
            );
        }

        System.out.println(
                "Total visitas encontradas: "
                        + visitasCaras.size()
        );

        hibernateService.cerrar();
    }
}