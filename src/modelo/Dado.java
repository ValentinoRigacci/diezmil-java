package modelo;

import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

public class Dado implements Serializable {
    private int valor;
    private boolean apartado;

    public Dado() {
        lanzar();
        this.apartado = false;
    }

    public void apartar(){this.apartado = true;}

    public void desapartar(){this.apartado = false;}

    public int getValor() {return valor;}

    public boolean isApartado() {return apartado;}

    public void lanzar() {
        if (!isApartado()) {
            this.valor = ThreadLocalRandom.current().nextInt(1, 7);
        }
    }
}
