package app;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import modelo.Partida;
import modelo.Persistencia;

import java.rmi.RemoteException;

public class AppServidor {
    public static final String IP_SERVIDOR = "127.0.0.1";
    public static final int PUERTO_SERVIDOR = 8888;

    public static void main(String[] args) {
        Partida modelo;
        if (Persistencia.hayPartidaGuardada()) {
            try {
                modelo = Persistencia.cargarPartida();
                System.out.println("Servidor: partida guardada cargada desde disco.");
            } catch (Exception e) {
                System.out.println("Servidor: no se pudo cargar el guardado, creando partida nueva.");
                modelo = new Partida();
            }
        } else {
            modelo = new Partida();
        }

        Servidor servidor = new Servidor(IP_SERVIDOR, PUERTO_SERVIDOR);
        try {
            servidor.iniciar(modelo);
            System.out.println("Servidor del 10.000 iniciado en " + IP_SERVIDOR + ":" + PUERTO_SERVIDOR);
        } catch (RemoteException | RMIMVCException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
