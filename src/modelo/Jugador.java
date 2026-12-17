package modelo;

import java.io.Serializable;

public class Jugador implements Serializable {
    private final String nombre;
    private int partidasGanadas;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.partidasGanadas = 0;
    }

    void registrarVictoria() {this.partidasGanadas++;}

    public String getNombre() {return nombre;}

    public int getPartidasGanadas() {return partidasGanadas;}
}
