package org.example.minispotify.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cancion implements Serializable {

    private Long id;
    private String nombre;
    private String artista;
    private String genero;
    private String duracion;

    public Cancion(String nombre, String artista, String genero, String duracion) {
        this.nombre = nombre;
        this.artista = artista;
        this.genero = genero;
        this.duracion = duracion;
    }
}