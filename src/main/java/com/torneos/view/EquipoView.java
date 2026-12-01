
package com.torneos.view;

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

public class EquipoView {

    private Button botonRegistrar;
    private Button botonActualizar;
    private Button botonEliminar;
    private Button botonLimpiar;
    private Button botonRegresar;

    private TableView<Equipo> tablaEquipos;

    private VBox formulario;
    private TextField campoNombre;
    private TextField campoCiudad;
    private TextField campoEntrenador;

    private Button botonGuardar;
    private Button botonCancelar;

    public void mostrar(Stage escenario) {

        // Título
        Label titulo = new Label("GESTIÓN DE EQUIPOS");

        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label("ADMINISTRACIÓN DE EQUIPOS REGISTRADOS");

        subtitulo.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #B8CBE5;"
        );

        // Botones principales
        botonRegistrar = crearBoton("Registrar equipo");
        botonActualizar = crearBoton("Actualizar equipo");
        botonEliminar = crearBoton("Eliminar equipo");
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
        Label tituloFormulario = new Label("DATOS DEL EQUIPO");

        tituloFormulario.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        campoNombre = crearCampo("Nombre del equipo");
        campoCiudad = crearCampo("Ciudad");
        campoEntrenador = crearCampo("Nombre del entrenador");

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
                campoCiudad,
                campoEntrenador,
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

        // Tabla
        tablaEquipos = new TableView<>();

        TableColumn<Equipo, Integer> columnaId =
                new TableColumn<>("ID");

        columnaId.setCellValueFactory(
                new PropertyValueFactory<>("idEquipo")
        );

        TableColumn<Equipo, String> columnaNombre =
                new TableColumn<>("Nombre");

        columnaNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        TableColumn<Equipo, String> columnaCiudad =
                new TableColumn<>("Ciudad");

        columnaCiudad.setCellValueFactory(
                new PropertyValueFactory<>("ciudad")
        );

        TableColumn<Equipo, String> columnaEntrenador =
                new TableColumn<>("Entrenador");

        columnaEntrenador.setCellValueFactory(
                new PropertyValueFactory<>("entrenador")
        );

        tablaEquipos.getColumns().addAll(
                columnaId,
                columnaNombre,
                columnaCiudad,
                columnaEntrenador
        );

        tablaEquipos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tablaEquipos.setPrefHeight(400);

        // Botón regresar
        botonRegresar = crearBoton("Regresar al menú");

        // Contenedor principal
        VBox contenedor = new VBox(
                18,
                titulo,
                subtitulo,
                botones,
                formulario,
                tablaEquipos,
                botonRegresar
        );

        contenedor.setAlignment(Pos.CENTER);
        contenedor.setPadding(new Insets(30));

        contenedor.setStyle(
                "-fx-background-color: #101D35;"
        );

        VBox.setVgrow(tablaEquipos,
                javafx.scene.layout.Priority.ALWAYS);

        // Escena
        Scene escena = new Scene(contenedor);

        escenario.setTitle("Gestión de equipos");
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

    // Crear botones con estilo uniforme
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

    // Crear campos de texto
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
        campoCiudad.clear();
        campoEntrenador.clear();
    }

    public TextField getCampoNombre() {
        return campoNombre;
    }

    public TextField getCampoCiudad() {
        return campoCiudad;
    }

    public TextField getCampoEntrenador() {
        return campoEntrenador;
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

    public TableView<Equipo> getTablaEquipos() {
        return tablaEquipos;
    }
}
