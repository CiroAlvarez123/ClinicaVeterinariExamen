package com.cesur.ciro;

import com.cesur.ciro.service.FicheroService;
import com.cesur.ciro.service.JDBCService;
import java.math.BigDecimal;
import java.io.IOException;
import java.sql.SQLException;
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
    }
}