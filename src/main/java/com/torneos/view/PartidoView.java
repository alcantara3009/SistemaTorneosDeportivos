package com.torneos.view;

import com.torneos.model.Partido;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class PartidoView {

    private TableView<Partido> tablaPartidos;

    private Button botonActualizar;
    private Button botonRegresar;

    public void mostrar(Stage escenario) {

        Label titulo = new Label("GESTIÓN DE PARTIDOS");
        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label(
                "Consulta de partidos generados automáticamente"
        );
        subtitulo.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #DCE5EF;"
        );

        tablaPartidos = new TableView<>();

        TableColumn<Partido, Integer> columnaId =
                new TableColumn<>("ID");

        columnaId.setCellValueFactory(
                new PropertyValueFactory<>("idPartido")
        );

        TableColumn<Partido, Integer> columnaJornada =
                new TableColumn<>("Jornada");

        columnaJornada.setCellValueFactory(
                new PropertyValueFactory<>("numeroJornada")
        );

        TableColumn<Partido, String> columnaTorneo =
                new TableColumn<>("Torneo");

        columnaTorneo.setCellValueFactory(
                new PropertyValueFactory<>("nombreTorneo")
        );

        TableColumn<Partido, Integer> columnaLocal =
                new TableColumn<>("Equipo local");

        columnaLocal.setCellValueFactory(
                new PropertyValueFactory<>("nombreEquipoLocal")
        );

        TableColumn<Partido, Integer> columnaVisitante =
                new TableColumn<>("Equipo visitante");

        columnaVisitante.setCellValueFactory(
                new PropertyValueFactory<>("nombreEquipoVisitante")
        );

        TableColumn<Partido, Object> columnaFecha =
                new TableColumn<>("Fecha");

        columnaFecha.setCellValueFactory(
                new PropertyValueFactory<>("fecha")
        );

        TableColumn<Partido, Object> columnaHora =
                new TableColumn<>("Hora");

        columnaHora.setCellValueFactory(
                new PropertyValueFactory<>("hora")
        );

        TableColumn<Partido, String> columnaEstado =
                new TableColumn<>("Estado");

        columnaEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado")
        );

        tablaPartidos.getColumns().addAll(
                columnaId,
                columnaTorneo,
                columnaJornada,
                columnaLocal,
                columnaVisitante,
                columnaFecha,
                columnaHora,
                columnaEstado
        );

        tablaPartidos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        botonActualizar = new Button("Actualizar tabla");
        botonRegresar = new Button("Regresar al menú");

        String estiloBoton =
                "-fx-background-color: #DCE5EF;" +
                        "-fx-text-fill: #20334D;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-padding: 10 20 10 20;";

        botonActualizar.setStyle(estiloBoton);
        botonRegresar.setStyle(estiloBoton);

        HBox botones = new HBox(15);
        botones.setAlignment(Pos.CENTER_RIGHT);
        botones.getChildren().addAll(
                botonActualizar,
                botonRegresar
        );

        VBox contenido = new VBox(18);
        contenido.setPadding(new Insets(30));
        contenido.setAlignment(Pos.TOP_CENTER);

        contenido.getChildren().addAll(
                titulo,
                subtitulo,
                tablaPartidos,
                botones
        );

        VBox.setVgrow(tablaPartidos, Priority.ALWAYS);

        contenido.setStyle("-fx-background-color: #101D35;");

        Scene escena = new Scene(contenido);

        escenario.setTitle("Gestión de Partidos");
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

    public TableView<Partido> getTablaPartidos() {
        return tablaPartidos;
    }

    public Button getBotonActualizar() {
        return botonActualizar;
    }

    public Button getBotonRegresar() {
        return botonRegresar;
    }
}