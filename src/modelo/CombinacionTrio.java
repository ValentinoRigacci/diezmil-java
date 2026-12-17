package modelo;

import java.util.ArrayList;
import java.util.List;

public class CombinacionTrio extends Combinacion {
    private final int valorBuscado;

    public CombinacionTrio(int valorBuscado, int puntaje) {
        super(puntaje);
        this.valorBuscado = valorBuscado;
    }

    @Override
    public int calcularPuntos(ArrayList<Dado> dadosDisponibles) {
        List<Dado> coincidentes = new ArrayList<>();
        for (Dado d : dadosDisponibles) {
            if (!d.isApartado() && d.getValor() == valorBuscado) {
                coincidentes.add(d);
            }
        }

        // Si hay 3 dados iguales, aparta exactamente 3 y suma el puntaje
        if (coincidentes.size() >= 3) {
            for (int i = 0; i < 3; i++) {
                coincidentes.get(i).apartar();
            }
            return puntaje;
        }
        return 0;
    }

}
