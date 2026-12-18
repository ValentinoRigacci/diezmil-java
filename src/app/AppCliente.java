package app;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import controlador.Controlador;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import vista.Vista;
import vista.VistaConsola;
import vista.VistaGrafica;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.SocketException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class AppCliente extends Application {

    @Override
    public void start(Stage stage) {
        Label lblTitulo = new Label("Conectar a partida - 10mil");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> cmbIpServidor = new ComboBox<>();
        cmbIpServidor.setEditable(true);
        cmbIpServidor.setMaxWidth(Double.MAX_VALUE);
        cmbIpServidor.getItems().addAll(obtenerIpsDisponibles());
        cmbIpServidor.setValue(cmbIpServidor.getItems().get(0));

        TextField txtPuertoServidor = new TextField("8888");

        ComboBox<String> cmbVista = new ComboBox<>();
        cmbVista.getItems().addAll("Vista Consola", "Vista Gráfica");
        cmbVista.setValue("Vista Consola");
        cmbVista.setMaxWidth(Double.MAX_VALUE);

        Button btnConectar = new Button("Conectar");
        btnConectar.setMaxWidth(Double.MAX_VALUE);

        btnConectar.setOnAction(e -> {
            String ipServidor = cmbIpServidor.getEditor().getText().trim();
            if (ipServidor.isEmpty()) {
                ipServidor = "127.0.0.1";
            }

            int puertoServidor;
            try {
                puertoServidor = Integer.parseInt(txtPuertoServidor.getText().trim());
            } catch (NumberFormatException ex) {
                mostrarAlerta("Error", "El puerto debe ser un número válido.");
                return;
            }

            try {
                int puertoCliente = obtenerPuertoLibre();
                Vista vista = cmbVista.getValue().equals("Vista Gráfica")
                        ? new VistaGrafica()
                        : new VistaConsola();

                Controlador controlador = new Controlador(vista);
                Cliente cliente = new Cliente("127.0.0.1", puertoCliente, ipServidor, puertoServidor);
                cliente.iniciar(controlador);

                stage.close();
                controlador.iniciar();
            } catch (RMIMVCException | RemoteException ex) {
                mostrarAlerta("Error de conexión",
                        "No se pudo conectar al servidor en " + ipServidor + ":" + puertoServidor + "\n" + ex.getMessage());
            } catch (IOException ex) {
                mostrarAlerta("Error", "No se pudo obtener un puerto libre local: " + ex.getMessage());
            }
        });

        VBox root = new VBox(10,
                lblTitulo,
                new Label("IP del Servidor:"), cmbIpServidor,
                new Label("Puerto del Servidor:"), txtPuertoServidor,
                new Label("Elegí la interfaz:"), cmbVista,
                btnConectar
        );
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER_LEFT);

        stage.setTitle("Cliente 10mil - Conexión");
        stage.setScene(new Scene(root, 320, 320));
        stage.show();
    }

    private List<String> obtenerIpsDisponibles() {
        List<String> ips = new ArrayList<>();
        ips.add("127.0.0.1");
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (!iface.isUp() || iface.isLoopback()) continue;

                Enumeration<InetAddress> direcciones = iface.getInetAddresses();
                while (direcciones.hasMoreElements()) {
                    InetAddress addr = direcciones.nextElement();
                    if (addr instanceof Inet4Address) {
                        String ip = addr.getHostAddress();
                        if (!ips.contains(ip)) {
                            ips.add(ip);
                        }
                    }
                }
            }
        } catch (SocketException ignored) {
        }
        return ips;
    }

    private int obtenerPuertoLibre() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}