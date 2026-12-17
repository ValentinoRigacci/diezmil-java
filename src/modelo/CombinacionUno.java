package modelo;

import java.util.ArrayList;

public class CombinacionUno extends Combinacion {

    public CombinacionUno() {
        super(100);
    }

    @Override
    public int calcularPuntos(ArrayList<Dado> dadosDisponibles) {
        int cant = 0;
        for (Dado d : dadosDisponibles) {
            if (d.getValor() == 1 && !d.isApartado()) {
                cant++;
                d.apartar();
            }
        }
        return cant * puntaje;
    }
}
