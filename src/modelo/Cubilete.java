package modelo;

import java.io.Serializable;
import java.util.ArrayList;

public class Cubilete implements Serializable {
    private final ArrayList<Dado> dados;

    public Cubilete() {
        this.dados = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            this.dados.add(new Dado());
        }
    }

    public void lanzarDisponibles() {
        for (Dado d : dados){
            d.lanzar();
        }
    }

    public ArrayList<Dado> getDados() {
        return dados;
    }

    public void desapartarTodos() {
        for (Dado d : dados){
            d.desapartar();
        }
    }

    public ArrayList<Dado> getDadosDisponibles() {
        ArrayList<Dado> dadosDisponibles = new ArrayList<>();
        for (Dado d : dados){
            if (!d.isApartado()) dadosDisponibles.add(d);
        }
        return dadosDisponibles;
    }

    public boolean hayDadosDisponibles() {
        for (Dado d : dados){
            if (!d.isApartado())  return true;
        }
        return false;
    }
}
