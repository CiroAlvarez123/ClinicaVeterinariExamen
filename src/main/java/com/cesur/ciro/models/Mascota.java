package com.cesur.ciro.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mascota")
@Getter
@Setter
@NoArgsConstructor


public class Mascota implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombre;

    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno")
    private String nombreDueno;

    @Column(name = "telefono_dueno")
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @OneToMany(
            mappedBy = "mascota",
            cascade = CascadeType.PERSIST, //cuando se guarde mascota hibernate tambien guarda sus visitas
            fetch = FetchType.LAZY
    )
    private List<Visita> visitas = new ArrayList<>();

    public void addVisita(Visita visita) {

        visitas.add(visita);
        visita.setMascota(this);
    }

    public void removeVisita(Visita visita) {

        visitas.remove(visita);
        visita.setMascota(null);
    }
}