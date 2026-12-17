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
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) {
        this.modelo = (IPartida) modeloRemoto;
    }

    public void iniciarConexion() {
        vista.pedirNombreJugador();
    }

    public void procesarEntrada(String texto) {
        if (nombreJugador == null) {
            registrarJugador(texto);
            return;
        }

        if (texto.equals("1")) {
            tirarDados();
        } else if (texto.equals("2")) {
            plantarse();
        } else {
            vista.mostrarError("Comando inválido. Ingresá 1 (Tirar) o 2 (Plantarse).");
        }
    }

    private void registrarJugador(String nombre) {
        try {
            this.nombreJugador = nombre;
            vista.setTituloJugador(nombre);

            if (!modelo.hayTurnoActual() && modelo.getGanador() == null) {
                modelo.agregarJugador(new Jugador(nombreJugador));
                vista.mostrarMensaje("Te uniste como " + nombreJugador + ".");

                if (modelo.getParticipaciones().size() >= 2) {
                    modelo.iniciar();
                } else {
                    vista.mostrarMensaje("Esperando a que se conecte otro jugador...");
                }
            } else {
                actualizarMarcador();
                actualizarVistaDados();
                actualizarVistaTurno();
                vista.mostrarMensaje("Conectado a la partida en curso como " + nombreJugador + ".");
            }
        } catch (RemoteException e) {
            this.nombreJugador = null;
            vista.mostrarError("Error de conexión con el servidor: " + e.getMessage());
        } catch (IllegalStateException e) {
            this.nombreJugador = null;
            vista.mostrarError(e.getMessage());
        }
    }

    public void tirarDados() {
        try {
            modelo.tirar(nombreJugador);
        } catch (RemoteException e) {
            vista.mostrarError("Error de red al tirar: " + e.getMessage());
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void plantarse() {
        try {
            modelo.plantarse(nombreJugador);
        } catch (RemoteException e) {
            vista.mostrarError("Error de red al plantarse: " + e.getMessage());
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    @Override
    public void actualizar(IObservableRemoto modeloRemoto, Object eventoObj) throws RemoteException {
        if (!(eventoObj instanceof EventoJuego evento)) return;

        switch (evento) {
            case PARTIDA_INICIADA, CAMBIO_TURNO:
                actualizarMarcador();
                actualizarVistaTurno();
                break;

            case TIRADA_REALIZADA:
                actualizarVistaDados();
                actualizarVistaTurno();
                break;

            case TURNO_PERDIDO:
                actualizarVistaDados();
                vista.mostrarMensaje("Sacaste cero!! Perdiste los puntos acumulados de este turno.");
                break;

            case TURNO_PLANTADO:
                if (modelo.hayTurnoActual()) {
                    vista.mostrarMensaje(
                            modelo.getNombreJugActual()+" se plantó y aseguró " + modelo.getPuntosDelTurno() + " pts.");
                }
                break;

            case PUNTOS_PASADOS:
                actualizarVistaDados();
                vista.mostrarMensaje("Te pasaste de " + modelo.getPuntajeObjetivo() + " puntos.");
                break;

            case PARTIDA_FINALIZADA:
                actualizarMarcador();
                Participacion ganador = modelo.getGanador();
                vista.mostrarGanador(
                        ganador.getNombreJug(),
                        ganador.getPartidasGanadasJug()
                );
                break;
        }
    }

    private void actualizarMarcador() throws RemoteException {
        ArrayList<Participacion> lista = modelo.getParticipaciones();
        String[] nombres = new String[lista.size()];
        int[] puntajes = new int[lista.size()];

        for (int i = 0; i < lista.size(); i++) {
            nombres[i] = lista.get(i).getJugador().getNombre();
            puntajes[i] = lista.get(i).getPuntosTotales();
        }
        vista.mostrarTablaPosiciones(nombres, puntajes);
    }

    private void actualizarVistaTurno() throws RemoteException {
        if (!modelo.hayTurnoActual()) return;

        String nombreActivo = modelo.getNombreJugActual();

        vista.mostrarEstadoTurno(
                modelo.getNombreJugActual(),
                modelo.getPuntosTotalesJugActual(),
                modelo.getPuntosDelTurno()
        );

        if (!nombreActivo.equalsIgnoreCase(nombreJugador)) {
            vista.mostrarMensaje("Esperando la jugada de " + nombreActivo + "...");
        }
    }

    private void actualizarVistaDados() throws RemoteException {
        ArrayList<Dado> dados = modelo.getDados();
        int[] valores = new int[dados.size()];
        boolean[] apartados = new boolean[dados.size()];

        for (int i = 0; i < dados.size(); i++) {
            valores[i] = dados.get(i).getValor();
            apartados[i] = dados.get(i).isApartado();
        }
        vista.mostrarDados(valores, apartados);
    }
}