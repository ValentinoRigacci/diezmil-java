package remoto;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import modelo.Dado;
import modelo.Jugador;
import modelo.Participacion;

import java.rmi.RemoteException;
import java.util.ArrayList;

public interface IPartida extends IObservableRemoto {
    void agregarJugador(String nombreJugador) throws RemoteException;
    void quitarJugador(String nombreJugador) throws RemoteException;
    void iniciar() throws RemoteException;
    void tirar(String nombreJugador) throws RemoteException;
    void plantarse(String nombreJugador) throws RemoteException;

    boolean hayTurnoActual() throws RemoteException;
    boolean hayGanador() throws RemoteException;
    String getNombreJugActual() throws RemoteException;
    int getPuntosDelTurno() throws RemoteException;
    int getPuntosTotalesJugActual() throws RemoteException;

    int[] getValoresDados() throws RemoteException;
    boolean[] getDadosApartados() throws RemoteException;

    String[] getNombresJugadores() throws RemoteException;
    int[] getPuntajesJugadores() throws RemoteException;

    String getNombreGanador() throws RemoteException;
    int getPartidasGanadasGanador() throws RemoteException;

    // datos del ultimo evento para evitar problemas de omunicacion por red
    String getUltimoJugadorEvento() throws RemoteException;
    int getUltimosPuntosEvento() throws RemoteException;

    // para el Ranking
    String[] getRankingNombres() throws RemoteException;
    int[] getRankingVictorias() throws RemoteException;

    int getPuntajeObjetivo() throws RemoteException;
}
