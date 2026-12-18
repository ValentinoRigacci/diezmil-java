package modelo;

import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import remoto.IPartida;
import java.io.IOException;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class Partida extends ObservableRemoto implements IPartida, Serializable {
    private static final int PUNTAJE_OBJETIVO = 10000;
    private static final int PUNTAJE_MINIMO_ENTRADA = 750;
    private static final int MAX_JUGADORES = 8;

    private final Cubilete cubilete;
    private final ArrayList<Combinacion> combinaciones;
    private final Queue<Participacion> participaciones;
    private final ArrayList<Jugador> rankingHistorico;

    private Turno turnoActual;
    private String nombreGanador;
    private int victoriasGanador;

    private String ultimoJugadorEvento;
    private int ultimosPuntosEvento;

    public Partida() {
        this.cubilete = new Cubilete();
        this.combinaciones = crearCombinacionesPorDefecto();
        this.participaciones = new LinkedList<>();
        this.rankingHistorico = Persistencia.cargarJugadores();
        this.ultimosPuntosEvento = 0;
        this.ultimoJugadorEvento = "";
    }

    @Override
    public void agregarJugador(String nombreJugador) throws RemoteException {
        if (nombreGanador != null) {
            throw new IllegalStateException("La partida ya finalizó.");
        }

        for (Participacion p : participaciones) {
            if (p.getNombreJugador().equalsIgnoreCase(nombreJugador)) {
                return;
            }
        }

        if (turnoActual != null) {
            throw new IllegalStateException("La partida ya comenzó, no se pueden unir más jugadores.");
        }
        if (participaciones.size() >= MAX_JUGADORES) {
            throw new IllegalStateException("La sala está llena (máximo " + MAX_JUGADORES + " jugadores).");
        }

        Jugador jugador = buscarOCrearJugador(nombreJugador);
        this.participaciones.add(new Participacion(jugador));
        this.ultimoJugadorEvento = nombreJugador;
        this.ultimosPuntosEvento = 0;
        notificarObservadores(EventoJuego.JUGADOR_UNIDO);
    }

    @Override
    public void quitarJugador(String nombreJugador) throws RemoteException {
        if (turnoActual != null) {
            throw new IllegalStateException("No podés salir una vez iniciada la partida.");
        }
        boolean eliminado = participaciones.removeIf(p -> p.getNombreJugador().equalsIgnoreCase(nombreJugador));
        if (eliminado) {
            this.ultimoJugadorEvento = nombreJugador;
            this.ultimosPuntosEvento = 0;
            notificarObservadores(EventoJuego.JUGADOR_SALIO);
        }
    }

    @Override
    public void iniciar() throws RemoteException {
        if (participaciones.size() < 2) {
            throw new IllegalStateException("Se necesitan al menos 2 jugadores para iniciar.");
        }
        if (turnoActual != null) {
            throw new IllegalStateException("La partida ya está en curso.");
        }
        crearSiguienteTurno();
        autoguardar();
        notificarObservadores(EventoJuego.PARTIDA_INICIADA);
    }

    @Override
    public void tirar(String nombreJugador) throws RemoteException {
        validarTurno(nombreJugador);
        turnoActual.tirar();

        EstadoTurno estado = turnoActual.getEstado();
        if (estado == EstadoTurno.PASADO) {
            this.ultimoJugadorEvento = nombreJugador;
            this.ultimosPuntosEvento = 0;
            notificarObservadores(EventoJuego.PUNTOS_PASADOS);
            avanzarTurno();
        } else if (estado == EstadoTurno.PERDIDO) {
            this.ultimoJugadorEvento = nombreJugador;
            this.ultimosPuntosEvento = 0;
            notificarObservadores(EventoJuego.TURNO_PERDIDO);
            avanzarTurno();
        } else {
            autoguardar();
            notificarObservadores(EventoJuego.TIRADA_REALIZADA);
        }
    }

    @Override
    public void plantarse(String nombreJugador) throws RemoteException {
        validarTurno(nombreJugador);
        int puntosAsegurados = turnoActual.getPuntosAcumulados();
        turnoActual.plantarse();

        if (turnoActual.getEstado() == EstadoTurno.PLANTADO) {
            this.ultimoJugadorEvento = nombreJugador;
            this.ultimosPuntosEvento = puntosAsegurados;
            notificarObservadores(EventoJuego.TURNO_PLANTADO);
            avanzarTurno();
        }
    }

    private void validarTurno(String nombreJugador) {
        if (turnoActual == null) {
            throw new IllegalStateException("La partida no está en curso.");
        }
        if (!turnoActual.getNombreJugador().equalsIgnoreCase(nombreJugador)) {
            throw new IllegalStateException("No es tu turno. Es el turno de " + turnoActual.getNombreJugador() + ".");
        }
    }

    private void avanzarTurno() throws RemoteException {
        if (turnoActual.getPuntosTotalesJugador() == PUNTAJE_OBJETIVO) {
            turnoActual.registrarVictoriaJugador();
            this.nombreGanador = turnoActual.getNombreJugador();
            this.victoriasGanador = turnoActual.getPartidasGanadasJugador();

            try {
                Persistencia.guardarJugadores(rankingHistorico);
            } catch (IOException e) {
                System.err.println("Error al guardar jugadores: " + e.getMessage());
            }

            Persistencia.borrarPartidaGuardada();
            notificarObservadores(EventoJuego.PARTIDA_FINALIZADA);

            // Dejar la sala lista para una nueva partida
            this.turnoActual = null;
            this.nombreGanador = null;
            this.victoriasGanador = 0;
            this.participaciones.clear();
            this.cubilete.desapartarTodos();
        } else {
            crearSiguienteTurno();
            autoguardar();
            notificarObservadores(EventoJuego.CAMBIO_TURNO);
        }
    }

    private void crearSiguienteTurno() {
        Participacion siguiente = participaciones.poll();
        participaciones.offer(siguiente);
        this.turnoActual = new Turno(siguiente, cubilete, combinaciones, PUNTAJE_MINIMO_ENTRADA, PUNTAJE_OBJETIVO);
    }

    private Jugador buscarOCrearJugador(String nombre) {
        for (Jugador j : rankingHistorico) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return j;
            }
        }
        Jugador nuevo = new Jugador(nombre);
        rankingHistorico.add(nuevo);
        return nuevo;
    }

    private void autoguardar() {
        try {
            Persistencia.guardarPartida(this);
        } catch (IOException e) {
            System.err.println("Error al autoguardar en servidor: " + e.getMessage());
        }
    }

    private ArrayList<Combinacion> crearCombinacionesPorDefecto() {
        ArrayList<Combinacion> lista = new ArrayList<>();
        lista.add(new CombinacionTrio(1, 1000));
        lista.add(new CombinacionTrio(6, 600));
        lista.add(new CombinacionTrio(5, 500));
        lista.add(new CombinacionTrio(4, 400));
        lista.add(new CombinacionTrio(3, 300));
        lista.add(new CombinacionTrio(2, 200));
        lista.add(new CombinacionUno());
        lista.add(new CombinacionCinco());
        return lista;
    }

    @Override
    public boolean hayTurnoActual() throws RemoteException { return turnoActual != null; }

    @Override
    public boolean hayGanador() throws RemoteException { return nombreGanador != null; }

    @Override
    public String getNombreJugActual() throws RemoteException {
        return turnoActual != null ? turnoActual.getNombreJugador() : "";
    }

    @Override
    public int getPuntosDelTurno() throws RemoteException {
        return turnoActual != null ? turnoActual.getPuntosAcumulados() : 0;
    }

    @Override
    public int getPuntosTotalesJugActual() throws RemoteException {
        return turnoActual != null ? turnoActual.getPuntosTotalesJugador() : 0;
    }

    @Override
    public int[] getValoresDados() throws RemoteException {
        ArrayList<Dado> dados = cubilete.getDados();
        int[] valores = new int[dados.size()];
        for (int i = 0; i < dados.size(); i++) valores[i] = dados.get(i).getValor();
        return valores;
    }

    @Override
    public boolean[] getDadosApartados() throws RemoteException {
        ArrayList<Dado> dados = cubilete.getDados();
        boolean[] apartados = new boolean[dados.size()];
        for (int i = 0; i < dados.size(); i++) apartados[i] = dados.get(i).isApartado();
        return apartados;
    }

    @Override
    public String[] getNombresJugadores() throws RemoteException {
        ArrayList<Participacion> lista = new ArrayList<>(participaciones);
        String[] nombres = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) nombres[i] = lista.get(i).getNombreJugador();
        return nombres;
    }

    @Override
    public int[] getPuntajesJugadores() throws RemoteException {
        ArrayList<Participacion> lista = new ArrayList<>(participaciones);
        int[] puntajes = new int[lista.size()];
        for (int i = 0; i < lista.size(); i++) puntajes[i] = lista.get(i).getPuntosTotales();
        return puntajes;
    }

    @Override
    public String getNombreGanador() throws RemoteException { return nombreGanador != null ? nombreGanador : ""; }

    @Override
    public int getPartidasGanadasGanador() throws RemoteException { return victoriasGanador; }

    @Override
    public String getUltimoJugadorEvento() throws RemoteException { return ultimoJugadorEvento; }

    @Override
    public int getUltimosPuntosEvento() throws RemoteException { return ultimosPuntosEvento; }

    @Override
    public String[] getRankingNombres() throws RemoteException {
        ArrayList<Jugador> ordenados = new ArrayList<>(rankingHistorico);
        ordenados.sort((a, b) -> Integer.compare(b.getPartidasGanadas(), a.getPartidasGanadas()));
        String[] nombres = new String[ordenados.size()];
        for (int i = 0; i < ordenados.size(); i++) nombres[i] = ordenados.get(i).getNombre();
        return nombres;
    }

    @Override
    public int[] getRankingVictorias() throws RemoteException {
        ArrayList<Jugador> ordenados = new ArrayList<>(rankingHistorico);
        ordenados.sort((a, b) -> Integer.compare(b.getPartidasGanadas(), a.getPartidasGanadas()));
        int[] victorias = new int[ordenados.size()];
        for (int i = 0; i < ordenados.size(); i++) victorias[i] = ordenados.get(i).getPartidasGanadas();
        return victorias;
    }

    @Override
    public int getPuntajeObjetivo() throws RemoteException {
        return PUNTAJE_OBJETIVO;
    }
}