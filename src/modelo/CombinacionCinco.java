package modelo;

import java.util.ArrayList;

public class CombinacionCinco extends Combinacion {

    public CombinacionCinco() {
        super(50);
    }

    @Override
    public int calcularPuntos(ArrayList<Dado> dadosDisponibles) {
        int cant = 0;
        for (Dado d : dadosDisponibles) {
            if (d.getValor() == 5 && !d.isApartado()) {
                cant++;
                d.apartar();
            }
        }
        return cant * puntaje;
    }
}

