package vista;

import controlador.Controlador;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

import java.util.function.Consumer;

public class VistaConsola implements Vista {

    private Controlador controlador;
    private Stage stage;
    private TextArea areaSalida;
    private TextField campoEntrada;
    private Button btnEnviar;

    private boolean partidaEnCurso = false;
    private boolean esMiTurno = false;
    private String nombreTurnoActual = "";

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        Platform.runLater(() -> {
            stage = new Stage();

            areaSalida = new TextArea();
            areaSalida.setEditable(false);
            areaSalida.setWrapText(true);
            areaSalida.setStyle(
                    "-fx-control-inner-background: #0c0c0c;" +
                            "-fx-text-fill: #e6e6e6;" +
                            "-fx-font-family: 'Consolas', 'Monospaced';" +
                            "-fx-font-size: 14px;" +
                            "-fx-border-color: #333333;"
            );

            campoEntrada = new TextField();
            campoEntrada.setPromptText("Escribir comando aquí...");
            campoEntrada.setStyle(
                    "-fx-background-color: #181818;" +
                            "-fx-text-fill: #90ee90;" +
                            "-fx-font-family: 'Consolas', 'Monospaced';" +
                            "-fx-font-size: 14px;" +
                            "-fx-border-color: #444444;" +
                            "-fx-padding: 8;"
            );

            btnEnviar = new Button("Enviar");
            btnEnviar.setStyle(
                    "-fx-background-color: #2c2c2c;" +
                            "-fx-text-fill: gold;" +
                            "-fx-font-family: 'Consolas', 'Monospaced';" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-padding: 8 16 8 16;" +
                            "-fx-cursor: hand;"
            );

            HBox barraEntrada = new HBox(8, campoEntrada, btnEnviar);
            HBox.setHgrow(campoEntrada, Priority.ALWAYS);
            barraEntrada.setPadding(new Insets(8, 0, 0, 0));

            BorderPane root = new BorderPane();
            root.setPadding(new Insets(10));
            root.setStyle("-fx-background-color: #121212;");
            root.setCenter(areaSalida);
            root.setBottom(barraEntrada);

            stage.setTitle("10mil - Vista Consola");
            stage.setScene(new Scene(root, 780, 560));
            stage.setOnCloseRequest(e -> {
                if (controlador != null) {
                    controlador.cancelarEspera();
                }
                System.exit(0);
            });
            stage.show();

            campoEntrada.requestFocus();
        });
    }

    // Implementacion de la interface Vista

    @Override
    public void mostrarMenuPrincipal() {
        Platform.runLater(() -> {
            if (areaSalida == null) return;

            escribir("\n========================================");
            escribir("             JUEGO 10.000");
            escribir("========================================");
            if (partidaEnCurso) {
                escribir("  1. Volver a la partida en curso");
            } else {
                escribir("  1. Unirse a la partida");
            }
            escribir("  2. Ver Top 5 histórico");
            escribir("  3. Ver Reglas");
            escribir("  4. Salir");
            escribir("----------------------------------------");
            escribir("Seleccionar una opción:");

            configurarEntrada(input -> {
                String cmd = input.toLowerCase();
                if (cmd.equals("1") || cmd.equals("unirse") || (partidaEnCurso && cmd.equals("volver"))) {
                    if (partidaEnCurso) {
                        volverAPartida();
                    } else {
                        pedirNombre();
                    }
                } else if (cmd.equals("2") || cmd.equals("ranking") || cmd.equals("top")) {
                    controlador.solicitarRanking();
                } else if (cmd.equals("3") || cmd.equals("reglas")) {
                    controlador.solicitarReglas();
                } else if (cmd.equals("4") || cmd.equals("salir")) {
                    System.exit(0);
                } else {
                    escribir("[!] Opción inválida. Ingresá un número del 1 al 4.");
                }
            });
        });
    }

    private void pedirNombre() {
        escribir("\n--- UNIRSE A LA PARTIDA ---");
        escribir("Ingresá tu nombre (o 'volver' para cancelar):");

        configurarEntrada(input -> {
            if (input.equalsIgnoreCase("volver")) {
                mostrarMenuPrincipal();
            } else {
                controlador.unirseAPartida(input);
            }
        });
    }

    private void volverAPartida() {
        escribir("\n--- VOLVISTE A LA PARTIDA ---");
        escribir("Comandos: tirar | plantarse | menu");
        configurarEntradaEnPartida();
    }

    @Override
    public void mostrarSalaEspera(String[] nombresJugadores) {
        Platform.runLater(() -> {
            if (areaSalida == null) return;
            partidaEnCurso = false;

            escribir("\n--- SALA DE ESPERA ---");
            if (nombresJugadores == null || nombresJugadores.length == 0) {
                escribir("  (Sin jugadores conectados)");
            } else {
                for (int i = 0; i < nombresJugadores.length; i++) {
                    escribir("  " + (i + 1) + ". " + nombresJugadores[i]);
                }
            }
            escribir("Comandos: iniciar | salir");

            configurarEntrada(input -> {
                String cmd = input.toLowerCase();
                if (cmd.equals("iniciar") || cmd.equals("1")) {
                    controlador.iniciarPartida();
                } else if (cmd.equals("salir") || cmd.equals("2")) {
                    controlador.cancelarEspera();
                } else {
                    escribir("[!] Comando invalido. Usa: iniciar | salir");
                }
            });
        });
    }

    @Override
    public void mostrarRanking(String[] nombres, int[] victorias) {
        Platform.runLater(() -> {
            if (areaSalida == null) return;

            escribir("\n--- TOP 5 HISTÓRICO ---");
            if (nombres == null || nombres.length == 0) {
                escribir("  Todavia no hay victorias registradas.");
            } else {
                int limite = Math.min(5, nombres.length);
                for (int i = 0; i < limite; i++) {
                    escribir("  " + (i + 1) + ". " + nombres[i] + " - " + victorias[i] + " victorias");
                }
            }
            configurarEntradaVolver();
        });
    }

    @Override
    public void mostrarReglas() {
        Platform.runLater(() -> {
            if (areaSalida == null) return;

            escribir("\n--- REGLAS DEL 10.000 ---");
            escribir("  * Se tiran 5 dados buscando sumar puntos.");
            escribir("  * Cada 1 vale 100 pts y cada 5 vale 50 pts.");
            escribir("  * Tres 1 valen 1000 pts; tres iguales de 2,3,4,5 o 6 valen ese valor x 100.");
            escribir("  * Necesitás al menos 750 pts en un turno para poder empezar a plantarte.");
            escribir("  * Si sacás 0 en una tirada, perdes lo acumulado en el turno.");
            escribir("  * Gana quien llegue exactamente al puntaje objetivo.");
            configurarEntradaVolver();
        });
    }

    @Override
    public void mostrarTurno(String nombreJugadorActual, int puntosTotales, int puntosDelTurno, boolean esMiTurno) {
        Platform.runLater(() -> {
            if (areaSalida == null) return;
            this.partidaEnCurso = true;
            this.nombreTurnoActual = nombreJugadorActual != null ? nombreJugadorActual : "";
            this.esMiTurno = esMiTurno;

            escribir("\n----------------------------------------");
            escribir("Turno de: " + this.nombreTurnoActual +
                    " | Total: " + puntosTotales +
                    " | Puntos del turno: " + puntosDelTurno);
            if (esMiTurno) {
                escribir(">> ¡ES TU TURNO! Comandos: tirar | plantarse | menu");
            } else {
                escribir("Esperando jugada de " + this.nombreTurnoActual + "... ('menu' para ver opciones)");
            }

            configurarEntradaEnPartida();
        });
    }

    @Override
    public void mostrarDados(int[] valores, boolean[] apartados) {
        Platform.runLater(() -> {
            if (areaSalida == null || valores == null || apartados == null) return;
            StringBuilder sb = new StringBuilder("Dados: ");
            for (int i = 0; i < valores.length; i++) {
                if (apartados[i]) {
                    sb.append("[").append(valores[i]).append("*] ");
                } else {
                    sb.append("[").append(valores[i]).append("] ");
                }
            }
            escribir(sb.toString());
        });
    }

    @Override
    public void mostrarTablaPosiciones(String[] nombres, int[] puntajes) {
        Platform.runLater(() -> {
            if (areaSalida == null || nombres == null || puntajes == null) return;
            escribir("\n[TABLA DE POSICIONES]");
            for (int i = 0; i < nombres.length; i++) {
                escribir("  - " + nombres[i] + ": " + puntajes[i] + " pts");
            }
        });
    }

    @Override
    public void mostrarGanador(String nombreGanador, int partidasGanadas, int puntajeObjetivo) {
        Platform.runLater(() -> {
            if (areaSalida == null) return;
            this.partidaEnCurso = false;
            this.esMiTurno = false;

            escribir("\n========================================");
            escribir("  ¡GANADOR: " + nombreGanador + "!");
            escribir("  Llegó a " + puntajeObjetivo + " puntos.");
            escribir("  Victorias históricas: " + partidasGanadas);
            escribir("========================================");
            configurarEntradaVolver();
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Platform.runLater(() -> {
            if (areaSalida == null || mensaje == null) return;
            escribir("[!] " + mensaje);
        });
    }

    @Override
    public void mostrarError(String error) {
        Platform.runLater(() -> {
            if (areaSalida == null || error == null) return;
            escribir("[!] " + error);
        });
    }

    // Configuración entrada

    private void configurarEntrada(Consumer<String> accion) {
        campoEntrada.setOnAction(e -> {
            String entradaTexto = campoEntrada.getText();
            campoEntrada.clear();
            if (entradaTexto == null) return;
            String input = entradaTexto.trim();
            if (input.isEmpty()) return;
            escribir("> " + input);
            accion.accept(input);
        });
        btnEnviar.setOnAction(campoEntrada.getOnAction());
    }

    private void configurarEntradaEnPartida() {
        configurarEntrada(input -> {
            String cmd = input.toLowerCase();
            if (cmd.equals("tirar") || cmd.equals("1")) {
                if (!esMiTurno) {
                    escribir("[!] No es tu turno. Turno actual: " + nombreTurnoActual);
                } else {
                    controlador.tirarDados();
                }
            } else if (cmd.equals("plantarse") || cmd.equals("2")) {
                if (!esMiTurno) {
                    escribir("[!] No es tu turno. Turno actual: " + nombreTurnoActual);
                } else {
                    controlador.plantarse();
                }
            } else if (cmd.equals("menu")) {
                mostrarMenuPrincipal();
            } else {
                escribir("[!] Comando inválido. Usá: tirar | plantarse | menu");
            }
        });
    }

    private void configurarEntradaVolver() {
        escribir("Escribí 'volver' para regresar al menú.");
        configurarEntrada(input -> {
            String cmd = input.toLowerCase();
            if (cmd.equals("volver") || cmd.equals("menu") || cmd.equals("1")) {
                mostrarMenuPrincipal();
            } else {
                escribir("[!] Escribí 'volver' para regresar al menú.");
            }
        });
    }

    private void escribir(String texto) {
        areaSalida.appendText(texto + "\n");
        areaSalida.setScrollTop(Double.MAX_VALUE);
    }
}