package com.torneos.view;

import com.torneos.model.Posicion;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class PosicionesView {

    private TableView<Posicion> tablaPosiciones;

    private ComboBox<String> comboTorneo;

    private Button botonConsultar;
    private Button botonRegresar;

    public void mostrar(Stage escenario) {

        Label titulo = new Label("TABLA DE POSICIONES");

        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label(
                "Clasificación de equipos por torneo"
        );

        subtitulo.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #DCE5EF;"
        );

        comboTorneo = new ComboBox<>();
        comboTorneo.setPromptText("Selecciona un torneo");
        comboTorneo.setMaxWidth(300);

        botonConsultar = new Button("Consultar posiciones");
        botonRegresar = new Button("Regresar al menú");

        String estiloBoton =
                "-fx-background-color: #DCE5EF;" +
                        "-fx-text-fill: #20334D;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-padding: 10 20 10 20;";

        botonConsultar.setStyle(estiloBoton);
        botonRegresar.setStyle(estiloBoton);

        HBox controles = new HBox(15);
        controles.setAlignment(Pos.CENTER);

        controles.getChildren().addAll(
                comboTorneo,
                botonConsultar
        );

        tablaPosiciones = new TableView<>();

        TableColumn<Posicion, Integer> columnaPosicion =
                new TableColumn<>("Posición");

        TableColumn<Posicion, String> columnaEquipo =
                new TableColumn<>("Equipo");

        TableColumn<Posicion, Integer> columnaJugados =
                new TableColumn<>("PJ");

        TableColumn<Posicion, Integer> columnaGanados =
                new TableColumn<>("PG");

        TableColumn<Posicion, Integer> columnaEmpatados =
                new TableColumn<>("PE");

        TableColumn<Posicion, Integer> columnaPerdidos =
                new TableColumn<>("PP");

        TableColumn<Posicion, Integer> columnaFavor =
                new TableColumn<>("GF");

        TableColumn<Posicion, Integer> columnaContra =
                new TableColumn<>("GC");

        TableColumn<Posicion, Integer> columnaDiferencia =
                new TableColumn<>("DG");

        TableColumn<Posicion, Integer> columnaPuntos =
                new TableColumn<>("PTS");

        columnaPosicion.setCellValueFactory(
                celda -> new javafx.beans.property.ReadOnlyObjectWrapper<>(
                        tablaPosiciones.getItems().indexOf(celda.getValue()) + 1
                )
        );

        columnaEquipo.setCellValueFactory(
                new PropertyValueFactory<>("nombreEquipo")
        );

        columnaJugados.setCellValueFactory(
                new PropertyValueFactory<>("partidosJugados")
        );

        columnaGanados.setCellValueFactory(
                new PropertyValueFactory<>("partidosGanados")
        );

        columnaEmpatados.setCellValueFactory(
                new PropertyValueFactory<>("partidosEmpatados")
        );

        columnaPerdidos.setCellValueFactory(
                new PropertyValueFactory<>("partidosPerdidos")
        );

        columnaFavor.setCellValueFactory(
                new PropertyValueFactory<>("golesFavor")
        );

        columnaContra.setCellValueFactory(
                new PropertyValueFactory<>("golesContra")
        );

        columnaDiferencia.setCellValueFactory(
                new PropertyValueFactory<>("diferenciaGoles")
        );

        columnaPuntos.setCellValueFactory(
                new PropertyValueFactory<>("puntos")
        );

        tablaPosiciones.getColumns().addAll(
                columnaPosicion,
                columnaEquipo,
                columnaJugados,
                columnaGanados,
                columnaEmpatados,
                columnaPerdidos,
                columnaFavor,
                columnaContra,
                columnaDiferencia,
                columnaPuntos
        );

        tablaPosiciones.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        HBox botones = new HBox(15);
        botones.setAlignment(Pos.CENTER_RIGHT);
        botones.getChildren().add(botonRegresar);

        VBox contenido = new VBox(20);

        contenido.setPadding(new Insets(30));
        contenido.setAlignment(Pos.TOP_CENTER);

        contenido.getChildren().addAll(
                titulo,
                subtitulo,
                controles,
                tablaPosiciones,
                botones
        );

        VBox.setVgrow(tablaPosiciones, Priority.ALWAYS);

        contenido.setStyle(
                "-fx-background-color: #101D35;"
        );

        Scene escena = new Scene(contenido);

        escenario.setTitle("Tabla de Posiciones");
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

    public TableView<Posicion> getTablaPosiciones() {
        return tablaPosiciones;
    }

    public ComboBox<String> getComboTorneo() {
        return comboTorneo;
    }

    public Button getBotonConsultar() {
        return botonConsultar;
    }

    public Button getBotonRegresar() {
        return botonRegresar;
    }
}