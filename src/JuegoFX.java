import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class JuegoFX extends Application {
    private JuegoLogica juego;
    private VBox[] panelesColumnas;
    private StackPane[] contenedoresReservas;
    private StackPane[] contenedoresFundaciones;
    private Button btnDeshacer;
    private Button btnRehacer;
    private Button btnPista;
    private Button btnHistorial;
    private Button btnAplicarHistorial;
    private Label lblInfoHistorial;
    private VBox panelHistorial;
    private Button btnAnteriorHist;
    private Button btnSiguienteHist;
    private boolean modoHistorialActivo;

    private enum OrigenTipo { COLUMNA, RESERVA }
    private OrigenTipo tipoSeleccionado = null;
    private int indiceSeleccionado = -1;

    @Override
    public void start(Stage primaryStage) {
        juego = new JuegoLogica();
        primaryStage.setTitle("Eight Off Solitaire");

        BorderPane root = new BorderPane();
        root.setBackground(new Background(new BackgroundFill(Color.DARKGREEN,
                CornerRadii.EMPTY, Insets.EMPTY)));
        root.setPadding(new Insets(10));

        // Panel izquierdo para el historial (inicialmente oculto)
        panelHistorial = crearPanelHistorial();
        panelHistorial.setVisible(false);
        panelHistorial.setManaged(false);
        root.setLeft(panelHistorial);

        // Panel superior con controles
        VBox panelSuperior = new VBox(10);
        panelSuperior.setPadding(new Insets(10));
        panelSuperior.setBackground(new Background(new BackgroundFill(Color.DARKGREEN,
                CornerRadii.EMPTY, Insets.EMPTY)));

        HBox panelControles = new HBox(10);
        panelControles.setAlignment(Pos.CENTER_LEFT);

        btnDeshacer = new Button("Deshacer");
        btnRehacer = new Button("Rehacer");
        btnPista = new Button("Pista");
        btnHistorial = new Button("Ver Historial");
        btnAplicarHistorial = new Button("Aplicar Estado");

        btnDeshacer.setTooltip(new Tooltip("Deshacer último movimiento"));
        btnRehacer.setTooltip(new Tooltip("Rehacer movimiento"));
        btnPista.setTooltip(new Tooltip("Mostrar un movimiento sugerido"));
        btnHistorial.setTooltip(new Tooltip("Ver historial de movimientos"));
        btnAplicarHistorial.setTooltip(new Tooltip("Continuar desde este estado del historial"));

        lblInfoHistorial = new Label("Modo juego activo");
        lblInfoHistorial.setTextFill(Color.WHITE);
        lblInfoHistorial.setFont(Font.font("Arial", FontWeight.BOLD, 12));

        panelControles.getChildren().addAll(btnDeshacer, btnRehacer, btnPista,
                btnHistorial, btnAplicarHistorial, lblInfoHistorial);

        // Panel de reservas (8 reservas en Eight Off)
        HBox panelReservas = new HBox(5);
        panelReservas.setAlignment(Pos.CENTER);
        contenedoresReservas = new StackPane[8];
        for (int i = 0; i < 8; i++) {
            final int idx = i;
            StackPane contenedor = crearContenedorCarta();
            contenedor.setOnMouseClicked(e -> manejarClicReserva(idx));
            contenedoresReservas[idx] = contenedor;
            panelReservas.getChildren().add(contenedor);
        }

        // Panel de fundaciones
        HBox panelFundaciones = new HBox(10);
        panelFundaciones.setAlignment(Pos.CENTER);
        contenedoresFundaciones = new StackPane[4];
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            StackPane contenedor = crearContenedorCarta();
            contenedor.setOnMouseClicked(e -> manejarClicFundacion(idx));
            contenedoresFundaciones[idx] = contenedor;
            panelFundaciones.getChildren().add(contenedor);
        }

        VBox panelCeldasFund = new VBox(5);
        panelCeldasFund.getChildren().addAll(panelReservas, panelFundaciones);

        panelSuperior.getChildren().addAll(panelControles, panelCeldasFund);
        root.setTop(panelSuperior);

        // Panel de columnas
        HBox tablero = new HBox(5);
        tablero.setAlignment(Pos.CENTER);
        tablero.setPadding(new Insets(10));
        tablero.setBackground(new Background(new BackgroundFill(Color.DARKGREEN,
                CornerRadii.EMPTY, Insets.EMPTY)));

        panelesColumnas = new VBox[8];
        for (int i = 0; i < 8; i++) {
            panelesColumnas[i] = crearPanelColumna(i);
            tablero.getChildren().add(panelesColumnas[i]);
        }
        root.setCenter(tablero);

        // Configurar listeners
        configurarListeners();

        refrescarUI();

        Scene scene = new Scene(root, 1300, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox crearPanelHistorial() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(250);
        panel.setBackground(new Background(new BackgroundFill(Color.DARKBLUE,
                new CornerRadii(5), Insets.EMPTY)));
        panel.setBorder(new Border(new BorderStroke(Color.GOLD,
                BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(2))));

        Label lblTitulo = new Label("MODO HISTORIAL");
        lblTitulo.setTextFill(Color.WHITE);
        lblTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label lblEstado = new Label("Solo Visualización");
        lblEstado.setTextFill(Color.LIGHTYELLOW);
        lblEstado.setFont(Font.font("Arial", FontWeight.NORMAL, 12));

        HBox panelNavegacion = new HBox(10);
        panelNavegacion.setAlignment(Pos.CENTER);

        btnAnteriorHist = new Button("← Anterior");
        btnSiguienteHist = new Button("Siguiente →");

        panelNavegacion.getChildren().addAll(btnAnteriorHist, btnSiguienteHist);

        Label lblInstrucciones = new Label("Navega por el historial para ver movimientos anteriores. Usa 'Aplicar Estado' para continuar desde aquí.");
        lblInstrucciones.setTextFill(Color.LIGHTYELLOW);
        lblInstrucciones.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        lblInstrucciones.setWrapText(true);

        panel.getChildren().addAll(lblTitulo, lblEstado, panelNavegacion, lblInstrucciones);
        return panel;
    }

    private void configurarListeners() {
        btnDeshacer.setOnAction(e -> {
            quitarResaltadoPista();
            if (juego.puedeDeshacer()) {
                juego.deshacer();
                refrescarUI();
            }
        });

        btnRehacer.setOnAction(e -> {
            quitarResaltadoPista();
            if (juego.puedeRehacer()) {
                juego.rehacer();
                refrescarUI();
            }
        });

        btnPista.setOnAction(e -> {
            quitarResaltadoPista();
            JuegoLogica.Move pista = juego.sugerirMovimiento();
            if (pista != null) {
                mostrarPista(pista);
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Sin movimientos");
                alert.setHeaderText(null);
                alert.setContentText("No hay movimientos posibles.\nEl juego ha terminado.");
                alert.showAndWait();
            }
        });

        btnHistorial.setOnAction(e -> {
            quitarResaltadoPista();
            activarModoHistorial();
        });

        btnAplicarHistorial.setOnAction(e -> {
            quitarResaltadoPista();
            juego.aplicarEstadoDesdeHistorial();
            desactivarModoHistorial();
            refrescarUI();
        });

        btnAnteriorHist.setOnAction(e -> {
            quitarResaltadoPista();
            navegarHistorialAnterior();
        });

        btnSiguienteHist.setOnAction(e -> {
            quitarResaltadoPista();
            navegarHistorialSiguiente();
        });
    }

    private void activarModoHistorial() {
        modoHistorialActivo = true;
        juego.activarModoHistorial();
        panelHistorial.setVisible(true);
        panelHistorial.setManaged(true);
        actualizarInfoHistorial();

        deshabilitarInteraccionJuego();
        btnAplicarHistorial.setDisable(false);
        actualizarBotonesHistorial();
    }

    private void desactivarModoHistorial() {
        modoHistorialActivo = false;
        panelHistorial.setVisible(false);
        panelHistorial.setManaged(false);
        habilitarInteraccionJuego();
        lblInfoHistorial.setText("Modo juego activo");
        lblInfoHistorial.setTextFill(Color.WHITE);
    }

    private void navegarHistorialAnterior() {
        if (juego.puedeDeshacerHistorial()) {
            juego.deshacerHistorial();
            refrescarUI();
            actualizarBotonesHistorial();
        }
    }

    private void navegarHistorialSiguiente() {
        if (juego.puedeRehacerHistorial()) {
            juego.rehacerHistorial();
            refrescarUI();
            actualizarBotonesHistorial();
        }
    }

    private void actualizarBotonesHistorial() {
        btnAnteriorHist.setDisable(!juego.puedeDeshacerHistorial());
        btnSiguienteHist.setDisable(!juego.puedeRehacerHistorial());
    }

    private void deshabilitarInteraccionJuego() {
        for (VBox columna : panelesColumnas) {
            columna.setDisable(true);
        }
        for (StackPane reserva : contenedoresReservas) {
            reserva.setDisable(true);
        }
        for (StackPane fundacion : contenedoresFundaciones) {
            fundacion.setDisable(true);
        }

        btnDeshacer.setDisable(true);
        btnRehacer.setDisable(true);
        btnPista.setDisable(true);
        btnHistorial.setDisable(true);
    }

    private void habilitarInteraccionJuego() {
        for (VBox columna : panelesColumnas) {
            columna.setDisable(false);
        }
        for (StackPane reserva : contenedoresReservas) {
            reserva.setDisable(false);
        }
        for (StackPane fundacion : contenedoresFundaciones) {
            fundacion.setDisable(false);
        }

        btnDeshacer.setDisable(!juego.puedeDeshacer());
        btnRehacer.setDisable(!juego.puedeRehacer());
        btnPista.setDisable(false);
        btnHistorial.setDisable(juego.getTamañoHistorial() <= 1);
        btnAplicarHistorial.setDisable(true);
    }

    private void actualizarInfoHistorial() {
        int posicion = juego.getPosicionHistorial();
        int total = juego.getTamañoHistorial();
        String descripcion = juego.getDescripcionMovimientoActual();

        if (modoHistorialActivo) {
            lblInfoHistorial.setText(String.format("Historial: %d - %s",
                    posicion, descripcion));
        } else {
            lblInfoHistorial.setText("Modo juego activo");
        }

        if (modoHistorialActivo) {
            actualizarBotonesHistorial();
        }
    }

    private StackPane crearContenedorCarta() {
        StackPane contenedor = new StackPane();
        contenedor.setPrefSize(80, 120);
        contenedor.setBackground(new Background(new BackgroundFill(Color.LIGHTGRAY,
                new CornerRadii(5), Insets.EMPTY)));
        contenedor.setBorder(new Border(new BorderStroke(Color.BLACK,
                BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(1))));
        return contenedor;
    }

    private VBox crearPanelColumna(int idx) {
        VBox col = new VBox();
        col.setAlignment(Pos.TOP_CENTER);
        col.setSpacing(-90);
        col.setBackground(new Background(new BackgroundFill(Color.LIGHTGRAY,
                CornerRadii.EMPTY, Insets.EMPTY)));
        col.setBorder(new Border(new BorderStroke(Color.BLACK,
                BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
        col.setPrefSize(100, 500);

        col.setOnMouseClicked(e -> manejarClicColumna(idx));
        return col;
    }

    private void manejarClicColumna(int col) {
        if (juego.isJuegoTerminado() || juego.isModoHistorial()) return;

        quitarResaltadoPista();

        if (tipoSeleccionado == null) {
            if (juego.getColumnas()[col].obtenerFin() != null) {
                tipoSeleccionado = OrigenTipo.COLUMNA;
                indiceSeleccionado = col;
                resaltarSeleccion();
            }
        } else {
            boolean exito = false;
            if (tipoSeleccionado == OrigenTipo.COLUMNA) {
                exito = juego.moverEntreColumnas(indiceSeleccionado, col);
            } else {
                exito = juego.moverDesdeReservaAColumna(indiceSeleccionado, col);
            }

            if (!exito) {
                mostrarAlerta("Error", "Movimiento inválido", Alert.AlertType.ERROR);
            }
            resetSeleccion();
            refrescarUI();
        }
    }

    private void manejarClicReserva(int reserva) {
        if (juego.isJuegoTerminado() || juego.isModoHistorial()) return;

        quitarResaltadoPista();

        if (tipoSeleccionado == null) {
            if (juego.getReservas()[reserva] != null) {
                tipoSeleccionado = OrigenTipo.RESERVA;
                indiceSeleccionado = reserva;
                resaltarSeleccion();
            }
        } else {
            boolean exito = false;
            if (tipoSeleccionado == OrigenTipo.COLUMNA) {
                // CAMBIO AQUÍ: Usar el método que especifica la reserva destino
                exito = juego.moverAReserva(indiceSeleccionado, reserva);
                if (!exito) {
                    mostrarAlerta("Error", "Reserva ocupada", Alert.AlertType.ERROR);
                }
            } else if (tipoSeleccionado == OrigenTipo.RESERVA) {
                exito = juego.moverEntreReservas(indiceSeleccionado, reserva);
            }

            if (!exito && tipoSeleccionado == OrigenTipo.RESERVA) {
                mostrarAlerta("Error", "No se puede mover entre reservas", Alert.AlertType.ERROR);
            }
            resetSeleccion();
            refrescarUI();
        }
    }

    private void manejarClicFundacion(int fundacion) {
        if (juego.isJuegoTerminado() || juego.isModoHistorial()) return;

        quitarResaltadoPista();

        if (tipoSeleccionado == null) return;

        boolean exito = false;
        if (tipoSeleccionado == OrigenTipo.COLUMNA) {
            exito = juego.moverAFundacionDesdeColumna(indiceSeleccionado, fundacion);
        } else {
            exito = juego.moverAFundacionDesdeReserva(indiceSeleccionado, fundacion);
        }

        if (!exito) {
            mostrarAlerta("Error", "No se puede mover a esta fundación", Alert.AlertType.ERROR);
        }
        resetSeleccion();
        refrescarUI();
    }

    private void resaltarSeleccion() {
        if (tipoSeleccionado == OrigenTipo.COLUMNA) {
            panelesColumnas[indiceSeleccionado].setBorder(new Border(new BorderStroke(Color.GOLD,
                    BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(3))));
        } else if (tipoSeleccionado == OrigenTipo.RESERVA) {
            contenedoresReservas[indiceSeleccionado].setBorder(new Border(new BorderStroke(Color.GOLD,
                    BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(3))));
        }
    }

    private void mostrarPista(JuegoLogica.Move pista) {
        switch (pista.type) {
            case COL_COL:
                resaltarPistaColumna(pista.origen);
                resaltarPistaColumna(pista.destino);
                break;
            case COL_CEL:
                resaltarPistaColumna(pista.origen);
                resaltarPistaReserva(pista.destino);
                break;
            case CEL_COL:
                resaltarPistaReserva(pista.origen);
                resaltarPistaColumna(pista.destino);
                break;
            case COL_FND:
                resaltarPistaColumna(pista.origen);
                resaltarPistaFundacion(pista.destino);
                break;
            case CEL_FND:
                resaltarPistaReserva(pista.origen);
                resaltarPistaFundacion(pista.destino);
                break;
        }
    }

    private void resaltarPistaColumna(int columna) {
        if (columna >= 0 && columna < 8) {
            panelesColumnas[columna].setBorder(new Border(new BorderStroke(Color.YELLOW,
                    BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(3))));
        }
    }

    private void resaltarPistaReserva(int reserva) {
        if (reserva >= 0 && reserva < 8) {
            contenedoresReservas[reserva].setBorder(new Border(new BorderStroke(Color.YELLOW,
                    BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(3))));
        }
    }

    private void resaltarPistaFundacion(int fundacion) {
        if (fundacion >= 0 && fundacion < 4) {
            contenedoresFundaciones[fundacion].setBorder(new Border(new BorderStroke(Color.YELLOW,
                    BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(3))));
        }
    }

    private void quitarResaltadoPista() {
        for (int i = 0; i < 8; i++) {
            panelesColumnas[i].setBorder(new Border(new BorderStroke(Color.BLACK,
                    BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
        }

        for (int i = 0; i < 8; i++) {
            contenedoresReservas[i].setBorder(new Border(new BorderStroke(Color.BLACK,
                    BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(1))));
        }

        for (int i = 0; i < 4; i++) {
            contenedoresFundaciones[i].setBorder(new Border(new BorderStroke(Color.BLACK,
                    BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(1))));
        }
    }

    private void resetSeleccion() {
        if (tipoSeleccionado == OrigenTipo.COLUMNA && indiceSeleccionado >= 0) {
            panelesColumnas[indiceSeleccionado].setBorder(new Border(new BorderStroke(Color.BLACK,
                    BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
        } else if (tipoSeleccionado == OrigenTipo.RESERVA && indiceSeleccionado >= 0) {
            contenedoresReservas[indiceSeleccionado].setBorder(new Border(new BorderStroke(Color.BLACK,
                    BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(1))));
        }

        tipoSeleccionado = null;
        indiceSeleccionado = -1;
    }

    private void refrescarUI() {
        quitarResaltadoPista();

        if (modoHistorialActivo) {
            actualizarInfoHistorial();
        }

        // Actualizar reservas
        Carta[] reservas = juego.getReservas();
        for (int i = 0; i < 8; i++) {
            StackPane contenedor = contenedoresReservas[i];
            contenedor.getChildren().clear();

            if (reservas[i] != null) {
                CardView cardView = crearCardView(reservas[i]);
                contenedor.getChildren().add(cardView);
                contenedor.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT,
                        CornerRadii.EMPTY, Insets.EMPTY)));
            } else {
                contenedor.setBackground(new Background(new BackgroundFill(Color.LIGHTGRAY,
                        new CornerRadii(5), Insets.EMPTY)));
            }
        }

        // Actualizar fundaciones
        ListaDobleCircular<Carta>[] fundaciones = juego.getFundaciones();
        for (int i = 0; i < 4; i++) {
            StackPane contenedor = contenedoresFundaciones[i];
            contenedor.getChildren().clear();

            Carta top = fundaciones[i].obtenerFin();
            if (top != null) {
                CardView cardView = crearCardView(top);
                contenedor.getChildren().add(cardView);
                contenedor.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT,
                        CornerRadii.EMPTY, Insets.EMPTY)));
            } else {
                Label label = new Label("F" + (i + 1));
                label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                label.setTextFill(Color.DARKGREEN);
                contenedor.getChildren().add(label);
                contenedor.setBackground(new Background(new BackgroundFill(Color.LIGHTGRAY,
                        new CornerRadii(5), Insets.EMPTY)));
            }
        }

        // Actualizar columnas
        ListaDobleCircular<Carta>[] columnas = juego.getColumnas();
        for (int i = 0; i < 8; i++) {
            panelesColumnas[i].getChildren().clear();

            NodoDoble<Carta> nodo = columnas[i].getInicio();
            int cardIndex = 0;
            if (nodo != null) {
                do {
                    CardView cardView = crearCardView(nodo.getDato());
                    cardView.setMaxWidth(Double.MAX_VALUE);
                    cardView.setAlignment(Pos.CENTER);

                    VBox.setMargin(cardView, new Insets(cardIndex * 1, 0, 0, 0));

                    panelesColumnas[i].getChildren().add(cardView);
                    nodo = nodo.getSig();
                    cardIndex++;
                } while (nodo != columnas[i].getInicio());
            }
        }

        // Verificar estado del juego
        if (juego.esVictoria()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Victoria");
            alert.setHeaderText(null);
            alert.setContentText("¡Felicidades! Has ganado el juego.");
            alert.showAndWait();
        } else if (!juego.hayMovimientosPosibles()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Fin del juego");
            alert.setHeaderText(null);
            alert.setContentText("No hay más movimientos posibles. Juego terminado.");
            alert.showAndWait();
        }

        // Actualizar estado de botones
        btnDeshacer.setDisable(!juego.puedeDeshacer() || modoHistorialActivo);
        btnRehacer.setDisable(!juego.puedeRehacer() || modoHistorialActivo);
        btnAplicarHistorial.setDisable(!modoHistorialActivo);
        btnHistorial.setDisable((juego.getTamañoHistorial() <= 1) || modoHistorialActivo);
    }

    private CardView crearCardView(Carta carta) {
        return new CardView(carta);
    }

    public class CardView extends StackPane {
        private Carta carta;
        private static final double CARD_WIDTH = 80;
        private static final double CARD_HEIGHT = 120;

        public CardView(Carta carta) {
            this.carta = carta;
            initializeCard();
        }

        private void initializeCard() {
            setPrefSize(CARD_WIDTH, CARD_HEIGHT);
            setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0.75, 0.75);");

            Rectangle cardRect = new Rectangle(CARD_WIDTH, CARD_HEIGHT);
            cardRect.setFill(Color.WHITE);
            cardRect.setArcWidth(CARD_WIDTH * 0.125);
            cardRect.setArcHeight(CARD_HEIGHT * 0.083);
            cardRect.setStroke(Color.BLACK);
            cardRect.setStrokeWidth(1.5);

            Text mainText = new Text(getCardText());
            double baseFontSize = CARD_HEIGHT * 0.1167;
            double enlargedFontSize = baseFontSize * 1.5;
            mainText.setFont(Font.font("Arial", FontWeight.BOLD, enlargedFontSize));
            mainText.setFill(getTextColor());

            Text cornerText = new Text(getCardText());
            double cornerFontSize = baseFontSize * 0.8;
            cornerText.setFont(Font.font("Arial", FontWeight.BOLD, cornerFontSize));
            cornerText.setFill(getTextColor());
            cornerText.setTranslateX(-CARD_WIDTH * 0.35);
            cornerText.setTranslateY(-CARD_HEIGHT * 0.35);

            getChildren().addAll(cardRect, mainText, cornerText);
        }

        private String getCardText() {
            String valorStr;
            switch (carta.getValor()) {
                case 1: valorStr = "A"; break;
                case 11: valorStr = "J"; break;
                case 12: valorStr = "Q"; break;
                case 13: valorStr = "K"; break;
                default: valorStr = String.valueOf(carta.getValor());
            }

            String suitStr;
            switch (carta.getPalo()) {
                case CORAZONES: suitStr = "♥"; break;
                case DIAMANTES: suitStr = "♦"; break;
                case TREBOLES: suitStr = "♣"; break;
                case PICAS: suitStr = "♠"; break;
                default: suitStr = "";
            }

            return valorStr + suitStr;
        }

        private Color getTextColor() {
            return carta.isRoja() ? Color.RED : Color.BLACK;
        }

        public Carta getCarta() {
            return carta;
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}