package app;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import controlador.Controlador;
import vista.Vista;
import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.RemoteException;

public class AppCliente {
    public static void main(String[] args) {
        Vista vista = new VistaConsola();
        Controlador controlador = new Controlador(vista);

        Cliente cliente = new Cliente("127.0.0.1", obtenerPuertoLibre(), AppServidor.IP_SERVIDOR, AppServidor.PUERTO_SERVIDOR);
        vista.iniciar();

        try {
            cliente.iniciar(controlador);
            controlador.iniciarConexion();
        } catch (RemoteException | RMIMVCException e) {
            vista.mostrarError("No se pudo conectar al servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int obtenerPuertoLibre() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            return 9999;
        }
    }
}