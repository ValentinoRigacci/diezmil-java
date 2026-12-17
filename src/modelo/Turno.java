package modelo;

import java.io.Serializable;
import java.util.ArrayList;

public class Turno implements Serializable {
    private final Participacion participacion;
    private final Cubilete cubilete;
    private final ArrayList<Combinacion> combinaciones;
    private final int puntajeMinimoEntrada;
    private final int puntajeObjetivo;

    private int puntosAcumulados;
    private EstadoTurno estado;

    Turno(Participacion participacion, Cubilete cubilete, ArrayList<Combinacion> combinaciones,
          int puntajeMinimoEntrada, int puntajeObjetivo) {
        this.participacion = participacion;
        this.cubilete = cubilete;
        this.combinaciones = combinaciones;
        this.puntajeMinimoEntrada = puntajeMinimoEntrada;
        this.puntajeObjetivo = puntajeObjetivo;
        this.puntosAcumulados = 0;
        this.estado = EstadoTurno.EN_CURSO;
        this.cubilete.desapartarTodos();
    }

    void tirar() {
        if (estado != EstadoTurno.EN_CURSO) {
            throw new IllegalStateException("El turno ya terminó.");
        }

        if (!cubilete.hayDadosDisponibles()) {
            cubilete.desapartarTodos();
        }

        cubilete.lanzarDisponibles();

        int puntosTirada = 0;
        for (Combinacion c : combinaciones) {
            puntosTirada += c.calcularPuntos(cubilete.getDadosDisponibles());
        }

        if (puntosTirada == 0) {
            this.puntosAcumulados = 0;
            this.estado = EstadoTurno.PERDIDO;
        } else {
            this.puntosAcumulados += puntosTirada;
            if (participacion.getPuntosTotales() + this.puntosAcumulados > puntajeObjetivo) {
                this.puntosAcumulados = 0;
                this.estado = EstadoTurno.PASADO;
            }
        }
    }

    void plantarse() {
        if (estado != EstadoTurno.EN_CURSO) {
            throw new IllegalStateException("El turno ya terminó.");
        }
        if (puntosAcumulados == 0) {
            throw new IllegalStateException("Tenés que tirar los dados antes de plantarte.");
        }

        boolean yaEntro = participacion.getPuntosTotales() > 0;
        if (!yaEntro && puntosAcumulados < puntajeMinimoEntrada) {
            throw new IllegalStateException("Necesitás al menos " + puntajeMinimoEntrada + " puntos en un turno para entrar.");
        }

        int nuevoTotal = participacion.getPuntosTotales() + puntosAcumulados;
        if (nuevoTotal > puntajeObjetivo) {
            throw new IllegalStateException("Te pasaste de " + puntajeObjetivo + " puntos. No podés plantarte.");
        }

        participacion.sumarPuntos(puntosAcumulados);
        this.estado = EstadoTurno.PLANTADO;
    }

    void registrarVictoriaJugador() {
        participacion.registrarVictoria();
    }

    public String getNombreJugador() { return participacion.getNombreJugador(); }
    public int getPuntosTotalesJugador() { return participacion.getPuntosTotales(); }
    public int getPartidasGanadasJugador() { return participacion.getPartidasGanadas(); }
    public int getPuntosAcumulados() { return puntosAcumulados; }
    public EstadoTurno getEstado() { return estado; }
}