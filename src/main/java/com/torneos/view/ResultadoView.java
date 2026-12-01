package com.torneos.view;

import com.torneos.model.Resultado;
import com.torneos.model.Partido;
import com.torneos.model.Equipo;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class ResultadoView {

    private TableView<Resultado> tablaResultados;

    private Button botonRegistrar;
    private Button botonActualizar;
    private Button botonEliminar;
    private Button botonLimpiar;
    private Button botonRegresar;
    private Button botonGuardar;
    private Button botonCancelar;
    private String nombreTorneo;
    private String nombreEquipoLocal;
    private String nombreEquipoVisitante;

    private ComboBox<Partido> comboPartido;
    private TextField campoGolesLocal;
    private TextField campoGolesVisitante;

    private VBox formulario;

    public void mostrar(Stage escenario) {

        Label titulo = new Label("GESTIÓN DE RESULTADOS");
        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        tablaResultados = new TableView<>();

        TableColumn<Resultado, Integer> columnaId =
                new TableColumn<>("ID");

        columnaId.setCellValueFactory(
                new PropertyValueFactory<>("idResultado")
        );

        TableColumn<Resultado, String> columnaTorneo =
                new TableColumn<>("Torneo");

        columnaTorneo.setCellValueFactory(
                new PropertyValueFactory<>("nombreTorneo")
        );

        TableColumn<Resultado, String> columnaEquipoLocal =
                new TableColumn<>("Equipo local");

        columnaEquipoLocal.setCellValueFactory(
                new PropertyValueFactory<>("nombreEquipoLocal")
        );

        TableColumn<Resultado, String> columnaEquipoVisitante =
                new TableColumn<>("Equipo visitante");

        columnaEquipoVisitante.setCellValueFactory(
                new PropertyValueFactory<>("nombreEquipoVisitante")
        );

        TableColumn<Resultado, Integer> columnaLocal =
                new TableColumn<>("Goles local");

        columnaLocal.setCellValueFactory(
                new PropertyValueFactory<>("golesLocal")
        );

        TableColumn<Resultado, Integer> columnaVisitante =
                new TableColumn<>("Goles visitante");

        columnaVisitante.setCellValueFactory(
                new PropertyValueFactory<>("golesVisitante")
        );

        TableColumn<Resultado, Object> columnaFecha =
                new TableColumn<>("Fecha de registro");

        columnaFecha.setCellValueFactory(
                new PropertyValueFactory<>("fechaRegistro")
        );

        tablaResultados.getColumns().addAll(
                columnaId,
                columnaTorneo,
                columnaEquipoLocal,
                columnaLocal,
                columnaVisitante,
                columnaEquipoVisitante,
                columnaFecha
        );

        tablaResultados.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        botonRegistrar = new Button("Registrar resultado");
        botonActualizar = new Button("Actualizar resultado");
        botonEliminar = new Button("Eliminar resultado");
        botonLimpiar = new Button("Limpiar selección");
        botonRegresar = new Button("Regresar al menú");

        String estiloBoton =
                "-fx-background-color: #DCE5EF;" +
                        "-fx-text-fill: #20334D;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-padding: 10 15 10 15;";

        botonRegistrar.setStyle(estiloBoton);
        botonActualizar.setStyle(estiloBoton);
        botonEliminar.setStyle(
                estiloBoton.replace("#DCE5EF", "#A83240")
                        .replace("#20334D", "white")
        );
        botonLimpiar.setStyle(estiloBoton);
        botonRegresar.setStyle(estiloBoton);

        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);
        botones.getChildren().addAll(
                botonRegistrar,
                botonActualizar,
                botonEliminar,
                botonLimpiar,
                botonRegresar
        );

        formulario = new VBox(12);
        formulario.setPadding(new Insets(20));
        formulario.setStyle(
                "-fx-background-color: #1C3152;" +
                        "-fx-background-radius: 8px;"
        );

        Label tituloFormulario = new Label("Datos del resultado");
        tituloFormulario.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        comboPartido = new ComboBox<>();
        comboPartido.setPromptText("Selecciona un partido");
        comboPartido.setMaxWidth(320);

        campoGolesLocal = new TextField();
        campoGolesVisitante = new TextField();

        campoGolesLocal.setPromptText("Goles del equipo local");
        campoGolesVisitante.setPromptText("Goles del equipo visitante");

        campoGolesLocal.setMaxWidth(320);
        campoGolesVisitante.setMaxWidth(320);

        botonGuardar = new Button("Guardar");
        botonCancelar = new Button("Cancelar");

        botonGuardar.setStyle(estiloBoton);
        botonCancelar.setStyle(estiloBoton);

        HBox botonesFormulario = new HBox(10);
        botonesFormulario.setAlignment(Pos.CENTER);
        botonesFormulario.getChildren().addAll(
                botonGuardar,
                botonCancelar
        );

        formulario.getChildren().addAll(
                tituloFormulario,
                comboPartido,
                campoGolesLocal,
                campoGolesVisitante,
                botonesFormulario
        );

        formulario.setAlignment(Pos.CENTER);
        formulario.setVisible(false);
        formulario.setManaged(false);

        VBox contenido = new VBox(18);
        contenido.setPadding(new Insets(30));
        contenido.setAlignment(Pos.TOP_CENTER);

        contenido.getChildren().addAll(
                titulo,
                tablaResultados,
                botones,
                formulario
        );

        VBox.setVgrow(tablaResultados, Priority.ALWAYS);

        contenido.setStyle("-fx-background-color: #101D35;");

        Scene escena = new Scene(contenido);

        escenario.setTitle("Gestión de Resultados");
        escenario.setScene(escena);

        Platform.runLater(() -> {
            escenario.setMaximized(true);
            escenario.setX(Screen.getPrimary()
                    .getVisualBounds().getMinX());
            escenario.setY(Screen.getPrimary()
                    .getVisualBounds().getMinY());
        });

        escenario.show();
    }

    public void configurarPartidos() {

        comboPartido.setConverter(new StringConverter<Partido>() {

            @Override
            public String toString(Partido partido) {

                if (partido == null) {
                    return "";
                }

                return "Partido " + partido.getIdPartido()
                        + " | Equipo " + partido.getIdEquipoLocal()
                        + " vs Equipo " + partido.getIdEquipoVisitante();
            }

            @Override
            public Partido fromString(String texto) {
                return null;
            }
        });
    }

    public TableView<Resultado> getTablaResultados() {
        return tablaResultados;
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

    public ComboBox<Partido> getComboPartido() {
        return comboPartido;
    }

    public TextField getCampoGolesLocal() {
        return campoGolesLocal;
    }

    public TextField getCampoGolesVisitante() {
        return campoGolesVisitante;
    }

    public void mostrarFormulario(boolean mostrar) {
        formulario.setVisible(mostrar);
        formulario.setManaged(mostrar);
    }

    public void limpiarFormulario() {
        comboPartido.getSelectionModel().clearSelection();
        campoGolesLocal.clear();
        campoGolesVisitante.clear();
    }

    public String getNombreTorneo() {
        return nombreTorneo;
    }

    public void setNombreTorneo(String nombreTorneo) {
        this.nombreTorneo = nombreTorneo;
    }

    public String getNombreEquipoLocal() {
        return nombreEquipoLocal;
    }

    public void setNombreEquipoLocal(String nombreEquipoLocal) {
        this.nombreEquipoLocal = nombreEquipoLocal;
    }

    public String getNombreEquipoVisitante() {
        return nombreEquipoVisitante;
    }

    public void setNombreEquipoVisitante(String nombreEquipoVisitante) {
        this.nombreEquipoVisitante = nombreEquipoVisitante;
    }
}