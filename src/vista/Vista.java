package vista;

import controlador.Controlador;

public interface Vista {
    void setControlador(Controlador controlador);
    void iniciar();
    void mostrarTablaPosiciones(String[] nombres, int[] puntajes);
    void mostrarEstadoTurno(String nombreJugador, int puntosAsegurados, int puntosEnRiesgo);
    void mostrarDados(int[] valores, boolean[] apartados);
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
    void mostrarGanador(String nombreGanador, int partidasGanadas);
    void pedirNombreJugador();
    void setTituloJugador(String nombre);
}
