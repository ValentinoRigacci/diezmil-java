package vista;

import controlador.Controlador;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

public class VistaGrafica implements Vista {

    private Controlador controlador;

    private Stage stage;
    private StackPane root;
    private BorderPane pantallaJuego;

    // para fondo
    private ImageView vistaFondo;
    private Image fondoMenu;
    private Image fondoJuego;

    // componentes de la vista
    private Image[] carasDados;
    private ImageView[] imgDados;
    private Label lblEstado;
    private Label lblJugadorLocal;
    private Label lblMisPuntos;
    private Label lblTurnoActual;
    private Label lblPuntosTurno;
    private Button btnTirar;
    private Button btnPlantarse;
    private VBox panelPuntajes;

    // Con valores para el constructor
    private final Random random = new Random();
    private Timeline animacionDados;
    private PauseTransition pausaCambioTurno;
    private String nombreTurnoActual = "";
    private boolean[] ultimosApartados = new boolean[5];
    private boolean tirando = false;
    private boolean partidaEnCurso = false;
    private boolean mostrarAvisoAntesDeTurno = false;

    // Para sincronizar el cambiar de los dados con la informacion mostrada
    private Runnable cambioTurnoPendiente = null;
    private String mensajePendiente = null;
    // Capa superpuesta que se usa para "tapar" el fondo -> menu, ranking, reglas, ganador
    private StackPane overlayGanador;

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        Platform.runLater(() -> {
            stage = new Stage();
            root = new StackPane();
            pantallaJuego = new BorderPane();

            fondoMenu = cargarImagen("/imagenes/fondoMenu.jpg");
            fondoJuego = cargarImagen("/imagenes/fondoJuegoPixelArt.jpg");

            vistaFondo = new ImageView(fondoMenu);
            vistaFondo.fitWidthProperty().bind(root.widthProperty());
            vistaFondo.fitHeightProperty().bind(root.heightProperty());

            construirPantallaJuego();

            root.getChildren().addAll(vistaFondo, crearMenuInicial());

            Scene scene = new Scene(root, 1200, 800);
            stage.setTitle("Juego 10mil");
            stage.setScene(scene);
            stage.setOnCloseRequest(e -> {
                controlador.desconectar();
                Platform.exit();
                System.exit(0);
            });
            stage.show();
        });
    }

    private void construirPantallaJuego() {
        carasDados = new Image[6];
        for (int i = 0; i < 6; i++) {
            carasDados[i] = cargarImagen("/imagenes/dado" + (i + 1) + ".png");
        }

        FlowPane flowDados = new FlowPane(15, 15);
        flowDados.setAlignment(Pos.CENTER);

        imgDados = new ImageView[5];
        for (int i = 0; i < imgDados.length; i++) {
            imgDados[i] = new ImageView(carasDados[0]);
            imgDados[i].setFitWidth(90);
            imgDados[i].setFitHeight(90);
            flowDados.getChildren().add(imgDados[i]);
        }

        lblEstado = new Label("Esperando inicio...");
        lblEstado.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");

        ImageView vistaTirar = new ImageView(cargarImagen("/imagenes/botonTirar.png"));
        vistaTirar.setFitWidth(220);
        vistaTirar.setPreserveRatio(true);

        btnTirar = new Button();
        btnTirar.setGraphic(vistaTirar);
        btnTirar.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        btnTirar.setDisable(true);
        btnTirar.setOnAction(e -> {
            if (tirando) return;
            tirando = true;
            btnTirar.setDisable(true);
            btnPlantarse.setDisable(true);
            lblEstado.setText("Tirando...");
            controlador.tirarDados();
        });

        ImageView vistaPlantarse = new ImageView(cargarImagen("/imagenes/botonPlantarse.png"));
        vistaPlantarse.setFitWidth(220);
        vistaPlantarse.setPreserveRatio(true);

        btnPlantarse = new Button();
        btnPlantarse.setGraphic(vistaPlantarse);
        btnPlantarse.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        btnPlantarse.setDisable(true);
        btnPlantarse.setOnAction(e -> {
            if (tirando) return;
            btnTirar.setDisable(true);
            btnPlantarse.setDisable(true);
            controlador.plantarse();
        });

        HBox hBoxBotones = new HBox(20, btnTirar, btnPlantarse);
        hBoxBotones.setAlignment(Pos.CENTER);

        VBox vBoxCentro = new VBox(25, lblEstado, flowDados, hBoxBotones);
        vBoxCentro.setAlignment(Pos.CENTER);

        lblJugadorLocal = new Label("Vos: -");
        lblJugadorLocal.setStyle("-fx-text-fill: #eeeeee; -fx-font-size: 22px; -fx-font-weight: bold;");

        lblMisPuntos = new Label("Puntos: 0");
        lblMisPuntos.setStyle("-fx-text-fill: #90ee90; -fx-font-size: 18px; -fx-font-weight: bold;");

        VBox infoJugadorLocal = new VBox(2, lblJugadorLocal, lblMisPuntos);
        infoJugadorLocal.setAlignment(Pos.CENTER_LEFT);

        lblTurnoActual = new Label("Turno de: -");
        lblTurnoActual.setStyle("-fx-text-fill: gold; -fx-font-size: 30px; -fx-font-weight: bold;");

        Button btnVolverMenu = new Button("Menú");
        btnVolverMenu.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.6);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 8 18 8 18;"
        );
        btnVolverMenu.setOnAction(e -> mostrarMenuPrincipal());

        StackPane barraSuperior = new StackPane(infoJugadorLocal, lblTurnoActual, btnVolverMenu);
        barraSuperior.setPadding(new Insets(18, 30, 10, 30));
        StackPane.setAlignment(infoJugadorLocal, Pos.CENTER_LEFT);
        StackPane.setAlignment(lblTurnoActual, Pos.CENTER);
        StackPane.setAlignment(btnVolverMenu, Pos.CENTER_RIGHT);

        double anchoPanel = 240;
        double margenDerecho = 40;

        panelPuntajes = new VBox(10);
        panelPuntajes.setPadding(new Insets(15));
        panelPuntajes.setPrefWidth(anchoPanel);
        panelPuntajes.setMaxHeight(380);
        panelPuntajes.setAlignment(Pos.TOP_CENTER);
        panelPuntajes.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.65);" +
                        "-fx-border-color: #666666;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        BorderPane.setMargin(panelPuntajes, new Insets(10, margenDerecho, 20, 0));
        BorderPane.setAlignment(panelPuntajes, Pos.CENTER_RIGHT);

        Region espacioIzq = new Region();
        espacioIzq.setPrefWidth(anchoPanel + margenDerecho);

        lblPuntosTurno = new Label("Puntos del turno: 0");
        lblPuntosTurno.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-color: rgba(0, 0, 0, 0.6);" +
                        "-fx-padding: 10 25 10 25;" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        HBox barraInferior = new HBox(lblPuntosTurno);
        barraInferior.setAlignment(Pos.CENTER);
        barraInferior.setPadding(new Insets(10, 0, 35, 0));

        pantallaJuego.setTop(barraSuperior);
        pantallaJuego.setLeft(espacioIzq);
        pantallaJuego.setCenter(vBoxCentro);
        pantallaJuego.setRight(panelPuntajes);
        pantallaJuego.setBottom(barraInferior);
    }

    //////////////////////////////////////////////////////////////////////
    // metodos de interface Vista

    @Override
    public void mostrarMenuPrincipal() {
        Platform.runLater(() -> {
            if (root == null) return;
            quitarOverlayGanador();
            cambiarPantalla(crearMenuInicial(), fondoMenu);
        });
    }

    @Override
    public void mostrarSalaEspera(String[] nombresJugadores) {
        Platform.runLater(() -> {
            if (root == null) return;
            partidaEnCurso = false;
            cambiarPantalla(crearPantallaSalaEspera(nombresJugadores), fondoMenu);
        });
    }

    @Override
    public void mostrarRanking(String[] nombres, int[] victorias) {
        Platform.runLater(() -> {
            if (root == null) return;
            cambiarPantalla(crearPantallaTop5(nombres, victorias), fondoMenu);
        });
    }

    @Override
    public void mostrarReglas() {
        Platform.runLater(() -> {
            if (root == null) return;
            cambiarPantalla(crearPantallaReglas(), fondoMenu);
        });
    }

    @Override
    public void mostrarTurno(String nombreJugadorActual, int puntosTotales, int puntosDelTurno, boolean esMiTurno) {
        Platform.runLater(() -> {
            if (root == null) return;

            Runnable aplicar = () -> aplicarTurno(nombreJugadorActual, puntosTotales, puntosDelTurno, esMiTurno);

            if (tirando) {
                cambioTurnoPendiente = aplicar;
            } else {
                aplicar.run();
            }
        });
    }

    private void aplicarTurno(String nombreJugadorActual, int puntosTotales, int puntosDelTurno, boolean esMiTurno) {
        boolean cambioDeJugador = !nombreTurnoActual.equalsIgnoreCase(nombreJugadorActual != null ? nombreJugadorActual : "");
        this.nombreTurnoActual = nombreJugadorActual != null ? nombreJugadorActual : "";
        this.partidaEnCurso = true;

        // Solo volvemos automáticamente a la mesa si el usuario no está viendo reglas/ranking en medio de la partida
        if (root.getChildren().size() > 1 && root.getChildren().get(1) == pantallaJuego) {
            vistaFondo.setImage(fondoJuego);
        } else if (cambioDeJugador || puntosDelTurno == 0) {
            cambiarPantalla(pantallaJuego, fondoJuego);
        }

        if (cambioDeJugador || puntosDelTurno == 0) {
            resetearOpacidadDados();
        }

        String miNombre = controlador != null ? controlador.getNombreJugador() : "";
        lblJugadorLocal.setText("Vos: " + (miNombre != null && !miNombre.isEmpty() ? miNombre : "-"));
        lblTurnoActual.setText("Turno de: " + this.nombreTurnoActual);
        lblPuntosTurno.setText("Puntos del turno: " + puntosDelTurno);

        if (esMiTurno) {
            lblMisPuntos.setText("Puntos: " + puntosTotales);
            btnTirar.setDisable(false);
            btnPlantarse.setDisable(puntosDelTurno == 0);
            lblEstado.setText(puntosDelTurno == 0 ? "¡Tu turno! Apretá para tirar" : "¿Tirás de nuevo o te plantás?");
        } else {
            btnTirar.setDisable(true);
            btnPlantarse.setDisable(true);
            lblEstado.setText("Esperando jugada de " + this.nombreTurnoActual + "...");
        }
    }

    @Override
    public void mostrarDados(int[] valores, boolean[] apartados) {
        Platform.runLater(() -> {
            if (root == null || valores == null || apartados == null) return;
            cambiarPantalla(pantallaJuego, fondoJuego);

            if (animacionDados != null) {
                animacionDados.stop();
            }
            if (pausaCambioTurno != null) {
                pausaCambioTurno.stop();
            }

            tirando = true;
            btnTirar.setDisable(true);
            btnPlantarse.setDisable(true);

            boolean[] apartadosPrevios = this.ultimosApartados.clone();
            this.ultimosApartados = apartados.clone();

            animacionDados = new Timeline(new KeyFrame(Duration.millis(70), ev -> {
                for (int i = 0; i < imgDados.length && i < valores.length; i++) {
                    if (!apartadosPrevios[i]) {
                        imgDados[i].setImage(carasDados[random.nextInt(6)]);
                    }
                }
            }));

            animacionDados.setCycleCount(8);
            animacionDados.setOnFinished(ev -> {
                aplicarEstadoFinalDados(valores, apartados);

                if (mensajePendiente != null) {
                    lblEstado.setText(mensajePendiente);
                    mensajePendiente = null;
                }

                if (mostrarAvisoAntesDeTurno) {
                    mostrarAvisoAntesDeTurno = false;
                    pausaCambioTurno = new PauseTransition(Duration.seconds(0.8));
                    pausaCambioTurno.setOnFinished(e2 -> finalizarCicloTiro());
                    pausaCambioTurno.play();
                } else {
                    finalizarCicloTiro();
                }
            });
            animacionDados.play();
        });
    }

    private void finalizarCicloTiro() {
        tirando = false;
        if (cambioTurnoPendiente != null) {
            Runnable pendiente = cambioTurnoPendiente;
            cambioTurnoPendiente = null;
            pendiente.run();
        }
    }

    private void resetearOpacidadDados() {
        this.ultimosApartados = new boolean[5];
        for (ImageView imgDado : imgDados) {
            imgDado.setOpacity(1.0);
        }
    }

    private void aplicarEstadoFinalDados(int[] valores, boolean[] apartados) {
        for (int i = 0; i < imgDados.length && i < valores.length; i++) {
            int idx = Math.max(0, Math.min(5, valores[i] - 1));
            imgDados[i].setImage(carasDados[idx]);
            imgDados[i].setOpacity(apartados[i] ? 0.55 : 1.0);
        }
    }

    @Override
    public void mostrarTablaPosiciones(String[] nombres, int[] puntajes) {
        Platform.runLater(() -> {
            if (root == null || nombres == null || puntajes == null) return;

            panelPuntajes.getChildren().clear();
            Label tituloTabla = new Label("PUNTAJES");
            tituloTabla.setStyle("-fx-text-fill: gold; -fx-font-size: 22px; -fx-font-weight: bold;");
            panelPuntajes.getChildren().add(tituloTabla);

            int maxPuntaje = 0;
            for (int p : puntajes) {
                if (p > maxPuntaje) maxPuntaje = p;
            }

            // Mantener orden fijo alfabético para que las filas no salten al rotar la cola en el servidor
            Integer[] indices = new Integer[nombres.length];
            for (int i = 0; i < nombres.length; i++) indices[i] = i;
            Arrays.sort(indices, (a, b) -> nombres[a].compareToIgnoreCase(nombres[b]));

            String miNombre = controlador != null ? controlador.getNombreJugador() : null;
            for (int idx : indices) {
                boolean esTurno = nombres[idx].equalsIgnoreCase(nombreTurnoActual);
                boolean vaGanando = maxPuntaje > 0 && puntajes[idx] == maxPuntaje;
                String prefijo = vaGanando ? "👑 " : "";
                agregarFilaPuntaje(panelPuntajes, prefijo + nombres[idx], puntajes[idx], esTurno, "");

                if (miNombre != null && nombres[idx].equalsIgnoreCase(miNombre)) {
                    lblMisPuntos.setText("Puntos: " + puntajes[idx]);
                }
            }
        });
    }

    @Override
    public void mostrarGanador(String nombreGanador, int partidasGanadas, int puntajeObjetivo) {
        Platform.runLater(() -> {
            if (root == null) return;

            partidaEnCurso = false;
            tirando = false;
            cambioTurnoPendiente = null;
            mensajePendiente = null;
            if (animacionDados != null) animacionDados.stop();
            if (pausaCambioTurno != null) pausaCambioTurno.stop();

            btnTirar.setDisable(true);
            btnPlantarse.setDisable(true);
            quitarOverlayGanador();

            overlayGanador = new StackPane();
            overlayGanador.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75);");

            Label lblTitulo = new Label("¡GANADOR!");
            lblTitulo.setStyle("-fx-text-fill: gold; -fx-font-size: 40px; -fx-font-weight: bold;");

            Label lblInfo = new Label(nombreGanador + " llegó a " + puntajeObjetivo + " puntos");
            lblInfo.setStyle("-fx-text-fill: white; -fx-font-size: 22px;");

            Label lblVictorias = new Label("Victorias históricas: " + partidasGanadas);
            lblVictorias.setStyle("-fx-text-fill: #90ee90; -fx-font-size: 18px; -fx-font-weight: bold;");

            Button btnVolver = crearBotonMenu("Volver al menú");
            btnVolver.setOnAction(e -> mostrarMenuPrincipal());

            VBox tarjeta = armarTarjetaModal(lblTitulo, lblInfo, lblVictorias, btnVolver);
            overlayGanador.getChildren().add(tarjeta);
            root.getChildren().add(overlayGanador);
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Platform.runLater(() -> {
            if (mensaje != null && (mensaje.contains("pasó") || mensaje.contains("sacó cero"))) {
                mostrarAvisoAntesDeTurno = true;
            }

            if (tirando) {
                mensajePendiente = mensaje;
            } else if (lblEstado != null) {
                lblEstado.setText(mensaje);
            }
        });
    }

    @Override
    public void mostrarError(String error) {
        Platform.runLater(() -> {
            tirando = false;
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Aviso");
            alert.setHeaderText(null);
            alert.setContentText(error);
            if (stage != null) {
                alert.initOwner(stage);
            }
            alert.showAndWait();

            if (partidaEnCurso && controlador != null && nombreTurnoActual.equalsIgnoreCase(controlador.getNombreJugador())) {
                btnTirar.setDisable(false);
                btnPlantarse.setDisable(false);
            }
        });
    }

//////////////////////////////////////////////////////////////////////
    // Utilidades internas

    private VBox crearMenuInicial() {
        Label titulo = new Label("JUEGO 10.000");
        titulo.setStyle("-fx-text-fill: gold; -fx-font-size: 48px; -fx-font-weight: bold;");

        Button btnPrincipal;
        if (partidaEnCurso) {
            btnPrincipal = crearBotonMenu("Volver a la partida");
            btnPrincipal.setOnAction(e -> cambiarPantalla(pantallaJuego, fondoJuego));
        } else {
            btnPrincipal = crearBotonMenu("Unirse a la partida");
            btnPrincipal.setOnAction(e -> cambiarPantalla(crearPantallaIngresoNombre(), fondoMenu));
        }

        Button btnTop5 = crearBotonMenu("Ver Top 5");
        Button btnReglas = crearBotonMenu("Ver Reglas");

        btnTop5.setOnAction(e -> controlador.solicitarRanking());
        btnReglas.setOnAction(e -> controlador.solicitarReglas());

        VBox menu = new VBox(20, titulo, btnPrincipal, btnTop5, btnReglas);
        menu.setAlignment(Pos.CENTER);
        return menu;
    }

    private VBox crearPantallaIngresoNombre() {
        Label titulo = new Label("UNIRSE A LA SALA");
        titulo.setStyle("-fx-text-fill: gold; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label lblPrompt = new Label("Ingresá tu nombre:");
        lblPrompt.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej: Messi");
        txtNombre.setMaxWidth(280);
        txtNombre.setStyle("-fx-font-size: 18px; -fx-padding: 8;");

        Button btnEntrar = crearBotonMenu("Entrar");
        btnEntrar.setOnAction(e -> controlador.unirseAPartida(txtNombre.getText()));
        txtNombre.setOnAction(e -> controlador.unirseAPartida(txtNombre.getText()));

        Button btnVolver = crearBotonMenu("Volver");
        btnVolver.setOnAction(e -> mostrarMenuPrincipal());

        return armarTarjetaModal(titulo, lblPrompt, txtNombre, btnEntrar, btnVolver);
    }

    private VBox crearPantallaSalaEspera(String[] nombresJugadores) {
        Label titulo = new Label("SALA DE ESPERA");
        titulo.setStyle("-fx-text-fill: gold; -fx-font-size: 32px; -fx-font-weight: bold;");

        VBox lista = new VBox(8);
        lista.setAlignment(Pos.CENTER);
        lista.setPrefWidth(320);

        if (nombresJugadores != null && nombresJugadores.length > 0) {
            for (int i = 0; i < nombresJugadores.length; i++) {
                Label lblJug = new Label((i + 1) + ". " + nombresJugadores[i]);
                lblJug.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
                lista.getChildren().add(lblJug);
            }
        } else {
            Label lblVacio = new Label("Esperando jugadores...");
            lblVacio.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 18px;");
            lista.getChildren().add(lblVacio);
        }

        Label lblHint = new Label("Se necesitan al menos 2 jugadores (máx. 8).");
        lblHint.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 14px;");

        Button btnIniciar = crearBotonMenu("Iniciar partida");
        btnIniciar.setDisable(nombresJugadores == null || nombresJugadores.length < 2);
        btnIniciar.setOnAction(e -> controlador.iniciarPartida());

        Button btnCancelar = crearBotonMenu("Salir de la sala");
        btnCancelar.setOnAction(e -> controlador.cancelarEspera());

        return armarTarjetaModal(titulo, lista, lblHint, btnIniciar, btnCancelar);
    }

    private VBox crearPantallaTop5(String[] nombres, int[] victorias) {
        Label titulo = new Label("TOP 5 HISTÓRICO");
        titulo.setStyle("-fx-text-fill: gold; -fx-font-size: 32px; -fx-font-weight: bold;");

        VBox lista = new VBox(10);
        lista.setPrefWidth(340);
        lista.setAlignment(Pos.CENTER);

        if (nombres == null || nombres.length == 0) {
            Label lblVacio = new Label("Todavía no hay victorias registradas.");
            lblVacio.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 18px;");
            lista.getChildren().add(lblVacio);
        } else {
            int limite = Math.min(5, nombres.length);
            for (int i = 0; i < limite; i++) {
                agregarFilaPuntaje(lista, (i + 1) + ". " + nombres[i], victorias[i], i == 0, " vic.");
            }
        }

        Button btnVolver = crearBotonMenu("Volver");
        btnVolver.setOnAction(e -> mostrarMenuPrincipal());

        return armarTarjetaModal(titulo, lista, btnVolver);
    }

    private VBox crearPantallaReglas() {
        Label titulo = new Label("REGLAS");
        titulo.setStyle("-fx-text-fill: gold; -fx-font-size: 32px; -fx-font-weight: bold;");

        Label texto = new Label(
                "• Se tiran 5 dados buscando sumar puntos.\n" +
                        "• Cada 1 vale 100 pts y cada 5 vale 50 pts.\n" +
                        "• Tres 1 valen 1000 pts; tres iguales de 2,3,4,5 o 6 valen ese valor × 100.\n" +
                        "• Necesitás al menos 750 pts en un turno para poder empezar a plantarte.\n" +
                        "• Si sacás cero puntos en una tirada, perdés lo acumulado del turno.\n" +
                        "• Gana quien llegue exactamente al puntaje objetivo."
        );
        texto.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-line-spacing: 6;");
        texto.setWrapText(true);

        Button btnVolver = crearBotonMenu("Volver");
        btnVolver.setOnAction(e -> mostrarMenuPrincipal());

        return armarTarjetaModal(titulo, texto, btnVolver);
    }

    private void cambiarPantalla(Node nuevaPantalla, Image nuevoFondo) {
        vistaFondo.setImage(nuevoFondo);
        if (root.getChildren().size() > 1) {
            root.getChildren().set(1, nuevaPantalla);
        } else {
            root.getChildren().add(nuevaPantalla);
        }
    }

    private void quitarOverlayGanador() {
        if (overlayGanador != null && root != null) {
            root.getChildren().remove(overlayGanador);
            overlayGanador = null;
        }
    }

    private VBox armarTarjetaModal(Node... contenido) {
        VBox tarjeta = new VBox(18, contenido);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setPadding(new Insets(35, 50, 35, 50));
        tarjeta.setMaxSize(600, 480);
        tarjeta.setStyle(
                "-fx-background-color: rgba(20, 20, 20, 0.9);" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;"
        );
        return tarjeta;
    }

    private void agregarFilaPuntaje(VBox panel, String nombre, int valor, boolean destacado, String sufijo) {
        String color = destacado ? "gold" : "white";
        String estilo = "-fx-text-fill: " + color + "; -fx-font-size: 18px; -fx-font-weight: bold;";

        Label lblNombre = new Label((destacado ? "► " : "") + nombre);
        lblNombre.setStyle(estilo);

        Label lblPuntos = new Label(valor + sufijo);
        lblPuntos.setStyle(estilo);

        Region separador = new Region();
        HBox.setHgrow(separador, Priority.ALWAYS);

        HBox fila = new HBox(lblNombre, separador, lblPuntos);
        fila.setAlignment(Pos.CENTER_LEFT);
        panel.getChildren().add(fila);
    }

    private Button crearBotonMenu(String texto) {
        Button btn = new Button(texto);
        btn.setPrefWidth(260);
        btn.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.7);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 12 20 12 20;"
        );
        return btn;
    }

    private Image cargarImagen(String ruta) {
        return new Image(Objects.requireNonNull(getClass().getResourceAsStream(ruta), "No se encontró el recurso: " + ruta));
    }
}