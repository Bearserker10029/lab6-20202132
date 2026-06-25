package org.example.minispotify.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistItem implements Serializable {

    public enum Estado { AGREGADO, ELIMINADO }

    private Cancion cancion;
    private LocalDateTime fechaAgregado;
    private Estado estado;

    public PlaylistItem(Cancion cancion) {
        this.cancion = cancion;
        this.fechaAgregado = LocalDateTime.now();
        this.estado = Estado.AGREGADO;
    }
}