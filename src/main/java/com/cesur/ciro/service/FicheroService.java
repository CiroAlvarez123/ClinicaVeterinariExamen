package com.cesur.ciro.service;

import com.fasterxml.jackson.databind.ObjectMapper;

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
}