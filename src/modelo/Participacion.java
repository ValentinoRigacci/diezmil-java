package modelo;

import java.io.Serializable;

public class Participacion implements Serializable {
    private final Jugador jugador;
    private int puntosTotales;

    Participacion(Jugador jugador) {
        this.jugador = jugador;
        this.puntosTotales = 0;
    }

    void sumarPuntos(int puntos) {
        this.puntosTotales += puntos;
    }

    void registrarVictoria() {
        this.jugador.registrarVictoria();
    }

    public String getNombreJugador() {
        return this.jugador.getNombre();
    }

    public int getPartidasGanadas() {
        return this.jugador.getPartidasGanadas();
    }

    public int getPuntosTotales() {
        return puntosTotales;
    }
}
