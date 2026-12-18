package app;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Partida;
import modelo.Persistencia;

import java.rmi.RemoteException;
import java.util.Optional;

public class AppServidor extends Application {

    private Servidor servidor;

    @Override
    public void start(Stage stage) {
        Label lblTitulo = new Label("Configuración del Servidor - 10mil");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtIp = new TextField("127.0.0.1");
        TextField txtPuerto = new TextField("8888");

        Button btnIniciar = new Button("Iniciar Servidor");
        btnIniciar.setMaxWidth(Double.MAX_VALUE);

        Label lblEstado = new Label("Estado: Detenido");
        lblEstado.setStyle("-fx-text-fill: #666666;");

        btnIniciar.setOnAction(e -> {
            String ip = txtIp.getText().trim();
            int puerto;
            try {
                puerto = Integer.parseInt(txtPuerto.getText().trim());
            } catch (NumberFormatException ex) {
                mostrarAlerta("Error", "El puerto debe ser un número válido.");
                return;
            }

            Partida modelo = crearOCargarPartida();
            servidor = new Servidor(ip, puerto);
            try {
                servidor.iniciar(modelo);
                lblEstado.setText("Estado: Escuchando en " + ip + ":" + puerto);
                lblEstado.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
                txtIp.setDisable(true);
                txtPuerto.setDisable(true);
                btnIniciar.setDisable(true);
            } catch (RMIMVCException | RemoteException ex) {
                mostrarAlerta("Error al iniciar servidor", ex.getMessage());
            }
        });

        VBox root = new VBox(10.0,
                lblTitulo,
                new Label("IP del servidor:"), txtIp,
                new Label("Puerto de escucha:"), txtPuerto,
                btnIniciar,
                lblEstado
        );
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER_LEFT);

        stage.setTitle("Servidor 10mil");
        stage.setScene(new Scene(root, 320, 290));
        stage.setOnCloseRequest(e -> System.exit(0));
        stage.show();
    }

    private Partida crearOCargarPartida() {
        if (Persistencia.hayPartidaGuardada()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Partida guardada");
            alert.setHeaderText("Se encontró una partida guardada.");
            alert.setContentText("¿Querés continuarla o empezar una nueva?");
            ButtonType btnContinuar = new ButtonType("Continuar");
            ButtonType btnNueva = new ButtonType("Nueva");
            alert.getButtonTypes().setAll(btnContinuar, btnNueva);

            Optional<ButtonType> resultado = alert.showAndWait();
            if (resultado.isPresent() && resultado.get() == btnContinuar) {
                try {
                    return Persistencia.cargarPartida();
                } catch (Exception ex) {
                    mostrarAlerta("Aviso", "No se pudo cargar la partida guardada. Se creará una nueva.");
                }
            } else {
                Persistencia.borrarPartidaGuardada();
            }
        }
        return new Partida();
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