package com.cesur.ciro;

import com.cesur.ciro.service.FicheroService;

import java.io.IOException;
import java.util.List;

public class Main {

    public static void main(String[] args)
            throws IOException {

        FicheroService ficherosService =
                new FicheroService();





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
    }
}