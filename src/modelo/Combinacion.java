package modelo;

import java.io.Serializable;
import java.util.ArrayList;

public abstract class Combinacion implements Serializable {
    protected int puntaje;

    public Combinacion(int puntaje) {
        this.puntaje = puntaje;
    }

    public abstract int calcularPuntos(ArrayList<Dado> dadosDisponibles);
}
