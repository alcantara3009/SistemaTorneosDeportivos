package com.torneos.view;

import com.torneos.model.Jugador;
import com.torneos.model.Equipo;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class JugadorView {

    private Button botonRegistrar;
    private Button botonActualizar;
    private Button botonEliminar;
    private Button botonLimpiar;
    private Button botonRegresar;

    private TableView<Jugador> tablaJugadores;

    private VBox formulario;

    private TextField campoNombre;
    private TextField campoNumero;
    private TextField campoPosicion;

    private ComboBox<Equipo> comboEquipo;

    private Button botonGuardar;
    private Button botonCancelar;

    public void mostrar(Stage escenario) {

        // Título
        Label titulo = new Label("GESTIÓN DE JUGADORES");

        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label(
                "ADMINISTRACIÓN DE JUGADORES REGISTRADOS"
        );

        subtitulo.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #B8CBE5;"
        );

        // Botones principales
        botonRegistrar = crearBoton("Registrar jugador");
        botonActualizar = crearBoton("Actualizar jugador");
        botonEliminar = crearBoton("Eliminar jugador");
        botonLimpiar = crearBoton("Limpiar selección");

        botonEliminar.setStyle(
                "-fx-background-color: #A83240;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;"
        );

        HBox botones = new HBox(
                12,
                botonRegistrar,
                botonActualizar,
                botonEliminar,
                botonLimpiar
        );

        botones.setAlignment(Pos.CENTER);

        // Formulario desplegable
        Label tituloFormulario = new Label("DATOS DEL JUGADOR");

        tituloFormulario.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        campoNombre = crearCampo("Nombre del jugador");

        campoNumero = crearCampo("Número de camiseta");

        campoPosicion = crearCampo("Posición del jugador");

        comboEquipo = new ComboBox<>();
        comboEquipo.setPromptText("Selecciona un equipo");
        comboEquipo.setMaxWidth(320);
        comboEquipo.setPrefHeight(38);

        botonGuardar = crearBoton("Guardar");
        botonCancelar = crearBoton("Cancelar");

        HBox botonesFormulario = new HBox(
                12,
                botonGuardar,
                botonCancelar
        );

        botonesFormulario.setAlignment(Pos.CENTER);

        formulario = new VBox(
                12,
                tituloFormulario,
                campoNombre,
                campoNumero,
                campoPosicion,
                comboEquipo,
                botonesFormulario
        );

        formulario.setAlignment(Pos.CENTER);
        formulario.setPadding(new Insets(20));
        formulario.setMaxWidth(430);

        formulario.setStyle(
                "-fx-background-color: #1C3152;" +
                        "-fx-background-radius: 12px;"
        );

        formulario.setVisible(false);
        formulario.setManaged(false);

        // Tabla de jugadores
        tablaJugadores = new TableView<>();

        TableColumn<Jugador, Integer> columnaId =
                new TableColumn<>("ID");

        columnaId.setCellValueFactory(
                new PropertyValueFactory<>("idJugador")
        );


        TableColumn<Jugador, String> columnaNombre =
                new TableColumn<>("Nombre");

        columnaNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        TableColumn<Jugador, Integer> columnaNumero =
                new TableColumn<>("Número");

        columnaNumero.setCellValueFactory(
                new PropertyValueFactory<>("numeroCamiseta")
        );

        TableColumn<Jugador, String> columnaPosicion =
                new TableColumn<>("Posición");

        columnaPosicion.setCellValueFactory(
                new PropertyValueFactory<>("posicion")
        );

        TableColumn<Jugador, Integer> columnaEquipo =
                new TableColumn<>("ID Equipo");

        columnaEquipo.setCellValueFactory(
                new PropertyValueFactory<>("nombreEquipo")
        );

        tablaJugadores.getColumns().addAll(
                columnaId,
                columnaNombre,
                columnaNumero,
                columnaPosicion,
                columnaEquipo
        );

        tablaJugadores.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tablaJugadores.setPrefHeight(400);

        // Botón regresar
        botonRegresar = crearBoton("Regresar al menú");

        // Contenedor principal
        VBox contenedor = new VBox(
                18,
                titulo,
                subtitulo,
                botones,
                formulario,
                tablaJugadores,
                botonRegresar
        );

        contenedor.setAlignment(Pos.CENTER);
        contenedor.setPadding(new Insets(30));

        contenedor.setStyle(
                "-fx-background-color: #101D35;"
        );

        VBox.setVgrow(
                tablaJugadores,
                javafx.scene.layout.Priority.ALWAYS
        );

        // Escena
        Scene escena = new Scene(contenedor);

        escenario.setTitle("Gestión de jugadores");
        escenario.setScene(escena);
        escenario.show();

        Platform.runLater(() -> {

            Rectangle2D pantalla =
                    Screen.getPrimary().getVisualBounds();

            escenario.setX(pantalla.getMinX());
            escenario.setY(pantalla.getMinY());
            escenario.setWidth(pantalla.getWidth());
            escenario.setHeight(pantalla.getHeight());

        });
    }

    // Crear botones
    private Button crearBoton(String texto) {

        Button boton = new Button(texto);

        boton.setPrefWidth(180);
        boton.setPrefHeight(40);

        boton.setStyle(
                "-fx-background-color: #DCE5EF;" +
                        "-fx-text-fill: #20334D;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;"
        );

        return boton;
    }

    // Crear campos
    private TextField crearCampo(String texto) {

        TextField campo = new TextField();

        campo.setPromptText(texto);
        campo.setMaxWidth(320);
        campo.setPrefHeight(38);

        return campo;
    }

    public void mostrarFormulario(boolean mostrar) {
        formulario.setVisible(mostrar);
        formulario.setManaged(mostrar);
    }

    public void limpiarFormulario() {
        campoNombre.clear();
        campoNumero.clear();
        campoPosicion.clear();
        comboEquipo.getSelectionModel().clearSelection();
    }

    public TextField getCampoNombre() {
        return campoNombre;
    }

    public TextField getCampoNumero() {
        return campoNumero;
    }

    public TextField getCampoPosicion() {
        return campoPosicion;
    }

    public ComboBox<Equipo> getComboEquipo() {
        return comboEquipo;
    }

    public Button getBotonRegistrar() {
        return botonRegistrar;
    }

    public Button getBotonActualizar() {
        return botonActualizar;
    }

    public Button getBotonEliminar() {
        return botonEliminar;
    }

    public Button getBotonLimpiar() {
        return botonLimpiar;
    }

    public Button getBotonRegresar() {
        return botonRegresar;
    }

    public Button getBotonGuardar() {
        return botonGuardar;
    }

    public Button getBotonCancelar() {
        return botonCancelar;
    }

    public TableView<Jugador> getTablaJugadores() {
        return tablaJugadores;
    }
}