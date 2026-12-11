package com.cesur.ciro.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.Comparator;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class FicheroService {

    public record MascotaJson(
            Integer id,
            String nombre,
            String especie,
            String fechaNacimiento,
            String nombreDueno,
            String telefonoDueno,
            String ultimaVisita,
            List<VisitaJson> visitas
    ) {}

    public record VisitaJson(
            Integer id,
            String fecha,
            String motivo,
            BigDecimal importe
    ) {}

    public List<MascotaJson> leerMascotas(String ruta)
            throws IOException {

        ObjectMapper mapper = new ObjectMapper();

        MascotaJson[] mascotas = mapper.readValue(
                new File(ruta),
                MascotaJson[].class
        );

        return Arrays.asList(mascotas);
    }



    // H2 generarAgenda
    public void generarAgenda(
            List<MascotaJson> mascotas,
            String fecha,
            String ruta
    ) throws IOException {

        mascotas.sort(Comparator.comparing(MascotaJson::nombre));

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(ruta))) {

            writer.write("Agenda del dia: " + fecha);
            writer.newLine();

            boolean hayVisitas = false;

            for (MascotaJson mascota : mascotas) {

                for (VisitaJson visita : mascota.visitas()) {

                    if (visita.fecha().equals(fecha)) {

                        writer.write(

                                "Mascota: "+mascota.nombre() + "\nMotivo: " +
                                        visita.motivo()
                        );

                        writer.newLine();

                        hayVisitas = true;
                    }
                }
            }

            if (!hayVisitas) {
                writer.write("No hay visitas para esta fecha");
                writer.newLine();
            }
        }
    }
}