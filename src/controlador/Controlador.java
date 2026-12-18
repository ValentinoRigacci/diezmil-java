package controlador;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import modelo.Dado;
import modelo.EventoJuego;
import modelo.Jugador;
import modelo.Participacion;
import remoto.IPartida;
import vista.Vista;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class Controlador implements IControladorRemoto {
    private IPartida modelo;
    private final Vista vista;
    private String nombreJugador;

    public Controlador(Vista vista) {
        this.vista = vista;
        this.vista.setControlador(this);
    }

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.modelo = (IPartida) modeloRemoto;
    }

    public void iniciar() {
        vista.iniciar();
        vista.mostrarMenuPrincipal();
    }

    // Acciones que llama la Vista pre-arranque

    public void unirseAPartida(String nombre) {
        try {
            if (nombre == null || nombre.trim().isEmpty()) {
                vista.mostrarError("El nombre no puede estar vacío.");
                return;
            }
            this.nombreJugador = nombre.trim();
            modelo.agregarJugador(this.nombreJugador);

            if (modelo.hayTurnoActual()) {
                vista.mostrarMensaje("Te reconectaste a la partida.");
                actualizarEstadoJuego();
                vista.mostrarDados(modelo.getValoresDados(), modelo.getDadosApartados());
            } else {
                vista.mostrarSalaEspera(modelo.getNombresJugadores());
            }
        } catch (IllegalStateException | RemoteException e) {
            this.nombreJugador = null;
            vista.mostrarError(e.getMessage());
        }
    }

    public void cancelarEspera() {
        try {
            if (nombreJugador != null && modelo != null && !modelo.hayTurnoActual()) {
                modelo.quitarJugador(nombreJugador);
                nombreJugador = null;
            }
            vista.mostrarMenuPrincipal();
        } catch (IllegalStateException | RemoteException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void solicitarRanking() {
        try {
            vista.mostrarRanking(modelo.getRankingNombres(), modelo.getRankingVictorias());
        } catch (RemoteException e) {
            vista.mostrarError("Error de conexión al obtener el ranking: " + e.getMessage());
        }
    }

    public void solicitarReglas() {
        vista.mostrarReglas();
    }

    public void iniciarPartida() {
        try {
            modelo.iniciar();
        } catch (IllegalStateException | RemoteException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    //Acciones que llama la Vista en partida

    public void tirarDados() {
        try {
            modelo.tirar(nombreJugador);
        } catch (IllegalStateException | RemoteException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void plantarse() {
        try {
            modelo.plantarse(nombreJugador);
        } catch (IllegalStateException | RemoteException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    // notificaciones que llegan desde el Servidor

    @Override
    public void actualizar(IObservableRemoto observable, Object evento) throws RemoteException {
        if (!(evento instanceof EventoJuego)) return;
        EventoJuego ev = (EventoJuego) evento;

        switch (ev) {
            case JUGADOR_UNIDO:
                if (nombreJugador != null && !modelo.hayTurnoActual()) {
                    vista.mostrarMensaje(modelo.getUltimoJugadorEvento() + " se unió a la sala.");
                    vista.mostrarSalaEspera(modelo.getNombresJugadores());
                }
                break;

            case JUGADOR_SALIO:
                if (nombreJugador != null && !modelo.hayTurnoActual()) {
                    vista.mostrarMensaje(modelo.getUltimoJugadorEvento() + " salió de la sala.");
                    vista.mostrarSalaEspera(modelo.getNombresJugadores());
                }
                break;

            case PARTIDA_INICIADA:
                vista.mostrarMensaje("La partida comenzó!!");
                actualizarEstadoJuego();
                break;

            case TIRADA_REALIZADA:
                vista.mostrarDados(modelo.getValoresDados(), modelo.getDadosApartados());
                actualizarTurnoActual();
                break;

            case TURNO_PLANTADO:
                vista.mostrarMensaje(
                        modelo.getUltimoJugadorEvento() + " se plantó y aseguró " + modelo.getUltimosPuntosEvento() + " pts."
                );
                break;

            case TURNO_PERDIDO:
                vista.mostrarDados(modelo.getValoresDados(), modelo.getDadosApartados());
                vista.mostrarMensaje(
                        modelo.getUltimoJugadorEvento() + " sacó cero y perdió los puntos del turno."
                );
                break;

            case PUNTOS_PASADOS:
                vista.mostrarDados(modelo.getValoresDados(), modelo.getDadosApartados());
                vista.mostrarMensaje(
                        modelo.getUltimoJugadorEvento() + " se pasó de 10.000 puntos y perdió el turno."
                );
                break;

            case CAMBIO_TURNO:
                actualizarEstadoJuego();
                break;

            case PARTIDA_FINALIZADA:
                vista.mostrarTablaPosiciones(modelo.getNombresJugadores(), modelo.getPuntajesJugadores());
                vista.mostrarGanador(
                        modelo.getNombreGanador(),
                        modelo.getPartidasGanadasGanador(),
                        modelo.getPuntajeObjetivo()
                );
                break;
        }
    }

    private void actualizarEstadoJuego() throws RemoteException {
        vista.mostrarTablaPosiciones(modelo.getNombresJugadores(), modelo.getPuntajesJugadores());
        if (modelo.hayTurnoActual()) {
            actualizarTurnoActual();
        }
    }

    private void actualizarTurnoActual() throws RemoteException {
        String actual = modelo.getNombreJugActual();
        boolean esMiTurno = nombreJugador != null && actual.equalsIgnoreCase(nombreJugador);
        vista.mostrarTurno(actual, modelo.getPuntosTotalesJugActual(), modelo.getPuntosDelTurno(), esMiTurno);
    }

    public void desconectar() {
        if (modelo != null) {
            try {
                modelo.removerObservador(this);
            } catch (RemoteException e) {
            }
        }
    }
}