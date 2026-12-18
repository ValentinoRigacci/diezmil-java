package vista;

import controlador.Controlador;

public interface Vista {
    void setControlador(Controlador controlador);
    void iniciar();

    // para menu inicial y sala de espera
    void mostrarMenuPrincipal();
    void mostrarSalaEspera(String[] nombresJugadores);
    void mostrarRanking(String[] nombres, int[] victorias);
    void mostrarReglas();

    // para mostrar durante la partida
    void mostrarTurno(String nombreJugadorActual, int puntosTotales, int puntosDelTurno, boolean esMiTurno);
    void mostrarDados(int[] valores, boolean[] apartados);
    void mostrarTablaPosiciones(String[] nombres, int[] puntajes);
    void mostrarGanador(String nombreGanador, int partidasGanadas, int puntajeObjetivo);

    // mostrar Mensajes y errores
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
}