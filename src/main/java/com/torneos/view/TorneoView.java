package com.torneos.view;

import com.torneos.model.Torneo;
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
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.util.StringConverter;
import java.util.List;
import javafx.scene.control.ScrollPane;

public class TorneoView {

    private Button botonRegistrar;
    private Button botonActualizar;
    private Button botonEliminar;
    private Button botonLimpiar;
    private Button botonRegresar;

    private TableView<Torneo> tablaTorneos;

    // Panel de equipos inscritos
    private VBox panelEquiposInscritos;
    private Label tituloEquiposInscritos;
    private ListView<Equipo> listaEquiposInscritos;

    private VBox formulario;

    private TextField campoNombre;
    private DatePicker campoFechaInicio;
    private DatePicker campoFechaFin;

    private ComboBox<String> comboFormato;
    private ComboBox<String> comboEstado;
    private ScrollPane scrollFormulario;

    private ListView<Equipo> listaEquipos;

    private Button botonGuardar;
    private Button botonCancelar;

    public void mostrar(Stage escenario) {

        // Título
        Label titulo = new Label("GESTIÓN DE TORNEOS");

        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label(
                "ADMINISTRACIÓN DE TORNEOS REGISTRADOS"
        );

        subtitulo.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #B8CBE5;"
        );

        // Botones principales
        botonRegistrar = crearBoton("Registrar torneo");
        botonActualizar = crearBoton("Actualizar torneo");
        botonEliminar = crearBoton("Eliminar torneo");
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
        Label tituloFormulario = new Label("DATOS DEL TORNEO");

        tituloFormulario.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        campoNombre = crearCampo("Nombre del torneo");

        campoFechaInicio = new DatePicker();
        campoFechaInicio.setPromptText("Fecha de inicio");
        campoFechaInicio.setMaxWidth(320);
        campoFechaInicio.setPrefHeight(38);

        campoFechaFin = new DatePicker();
        campoFechaFin.setPromptText("Fecha de finalización");
        campoFechaFin.setMaxWidth(320);
        campoFechaFin.setPrefHeight(38);

        comboFormato = new ComboBox<>();
        comboFormato.getItems().addAll(
                "Liga",
                "Eliminación directa"
        );
        comboFormato.setPromptText("Selecciona el formato");
        comboFormato.setMaxWidth(320);
        comboFormato.setPrefHeight(38);

        comboEstado = new ComboBox<>();
        comboEstado.getItems().addAll(
                "Programado",
                "En curso",
                "Finalizado"
        );
        comboEstado.setPromptText("Selecciona el estado");
        comboEstado.setMaxWidth(320);
        comboEstado.setPrefHeight(38);

        // Equipos participantes
        Label tituloEquipos = new Label("EQUIPOS PARTICIPANTES");

        tituloEquipos.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        listaEquipos = new ListView<>();
        listaEquipos.getSelectionModel().setSelectionMode(
                SelectionMode.MULTIPLE
        );

        listaEquipos.setPrefHeight(130);
        listaEquipos.setMaxWidth(320);

        listaEquipos.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Equipo equipo, boolean vacio) {
                super.updateItem(equipo, vacio);

                if (vacio || equipo == null) {
                    setText(null);
                } else {
                    setText(equipo.getNombre());
                }
            }
        });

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
                campoFechaInicio,
                campoFechaFin,
                comboFormato,
                comboEstado,
                tituloEquipos,
                listaEquipos,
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

        scrollFormulario = new ScrollPane(formulario);

        scrollFormulario.setFitToWidth(true);
        scrollFormulario.setPrefWidth(470);
        scrollFormulario.setMaxWidth(470);
        scrollFormulario.setPrefHeight(450);
        scrollFormulario.setStyle(
                "-fx-background: #101D35;" +
                        "-fx-background-color: #101D35;"
        );

        scrollFormulario.setVisible(false);
        scrollFormulario.setManaged(false);

        // Tabla de torneos
        tablaTorneos = new TableView<>();

        TableColumn<Torneo, Integer> columnaId =
                new TableColumn<>("ID");

        columnaId.setCellValueFactory(
                new PropertyValueFactory<>("idTorneo")
        );

        TableColumn<Torneo, String> columnaNombre =
                new TableColumn<>("Nombre");

        columnaNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre")
        );

        TableColumn<Torneo, java.time.LocalDate> columnaInicio =
                new TableColumn<>("Fecha de inicio");

        columnaInicio.setCellValueFactory(
                new PropertyValueFactory<>("fechaInicio")
        );

        TableColumn<Torneo, java.time.LocalDate> columnaFin =
                new TableColumn<>("Fecha de fin");

        columnaFin.setCellValueFactory(
                new PropertyValueFactory<>("fechaFin")
        );

        TableColumn<Torneo, String> columnaFormato =
                new TableColumn<>("Formato");

        columnaFormato.setCellValueFactory(
                new PropertyValueFactory<>("formato")
        );

        TableColumn<Torneo, String> columnaEstado =
                new TableColumn<>("Estado");

        columnaEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado")
        );

        tablaTorneos.getColumns().addAll(
                columnaId,
                columnaNombre,
                columnaInicio,
                columnaFin,
                columnaFormato,
                columnaEstado
        );

        tablaTorneos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tablaTorneos.setPrefHeight(400);

        // Panel de equipos inscritos
        tituloEquiposInscritos = new Label(
                "SELECCIONA UN TORNEO PARA VER SUS EQUIPOS"
        );

        tituloEquiposInscritos.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        listaEquiposInscritos = new ListView<>();
        listaEquiposInscritos.setPrefHeight(200);
        listaEquiposInscritos.setMinHeight(180);
        listaEquiposInscritos.setMaxWidth(Double.MAX_VALUE);

        listaEquiposInscritos.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Equipo equipo, boolean vacio) {
                super.updateItem(equipo, vacio);

                if (vacio || equipo == null) {
                    setText(null);
                } else {
                    setText(equipo.getNombre());
                }
            }
        });

        panelEquiposInscritos = new VBox(
                8,
                tituloEquiposInscritos,
                listaEquiposInscritos
        );

        panelEquiposInscritos.setPadding(new Insets(15));
        panelEquiposInscritos.setMaxWidth(Double.MAX_VALUE);

        panelEquiposInscritos.setStyle(
                "-fx-background-color: #1C3152;" +
                        "-fx-background-radius: 10px;"
        );

        // Botón regresar
        botonRegresar = crearBoton("Regresar al menú");

        // Distribución del panel de equipos y botón regresar
        HBox panelInferior = new HBox(
                25,
                panelEquiposInscritos,
                botonRegresar
        );

        panelInferior.setAlignment(Pos.CENTER);
        panelInferior.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
                panelEquiposInscritos,
                javafx.scene.layout.Priority.ALWAYS
        );

        // Contenedor principal
        VBox contenedor = new VBox(
                18,
                titulo,
                subtitulo,
                botones,
                scrollFormulario,
                tablaTorneos,
                panelInferior
        );

        contenedor.setAlignment(Pos.CENTER);
        contenedor.setPadding(new Insets(30));

        contenedor.setStyle(
                "-fx-background-color: #101D35;"
        );

        VBox.setVgrow(
                tablaTorneos,
                javafx.scene.layout.Priority.ALWAYS
        );

        // Escena
        Scene escena = new Scene(contenedor);

        escenario.setTitle("Gestión de torneos");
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

    public void mostrarScrollFormulario(boolean mostrar) {

        formulario.setVisible(mostrar);
        formulario.setManaged(mostrar);

        scrollFormulario.setVisible(mostrar);
        scrollFormulario.setManaged(mostrar);
    }

    public void mostrarPanelEquiposInscritos(boolean mostrar) {
        panelEquiposInscritos.setVisible(mostrar);
        panelEquiposInscritos.setManaged(mostrar);
    }

    public void mostrarEquiposInscritos(
            Torneo torneo,
            List<Equipo> equipos
    ) {
        if (torneo == null) {
            tituloEquiposInscritos.setText(
                    "SELECCIONA UN TORNEO PARA VER SUS EQUIPOS"
            );

            listaEquiposInscritos.getItems().clear();
            return;
        }

        tituloEquiposInscritos.setText(
                "EQUIPOS INSCRITOS EN: " + torneo.getNombre()
        );

        listaEquiposInscritos.getItems().setAll(equipos);
    }

    public void limpiarFormulario() {
        campoNombre.clear();
        campoFechaInicio.setValue(null);
        campoFechaFin.setValue(null);
        comboFormato.getSelectionModel().clearSelection();
        comboEstado.getSelectionModel().clearSelection();
        listaEquipos.getSelectionModel().clearSelection();
    }

    public TextField getCampoNombre() {
        return campoNombre;
    }

    public DatePicker getCampoFechaInicio() {
        return campoFechaInicio;
    }

    public DatePicker getCampoFechaFin() {
        return campoFechaFin;
    }

    public ComboBox<String> getComboFormato() {
        return comboFormato;
    }

    public ComboBox<String> getComboEstado() {
        return comboEstado;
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

    public TableView<Torneo> getTablaTorneos() {
        return tablaTorneos;
    }

    public ListView<Equipo> getListaEquipos() {
        return listaEquipos;
    }

    public List<Equipo> getEquiposSeleccionados() {
        return listaEquipos.getSelectionModel().getSelectedItems();
    }
}