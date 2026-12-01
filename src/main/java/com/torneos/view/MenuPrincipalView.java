package com.torneos.view;

import com.torneos.controller.EquipoController;
import com.torneos.controller.JugadorController;
import com.torneos.controller.TorneoController;
import com.torneos.view.PartidoView;
import com.torneos.controller.PartidoController;
import com.torneos.controller.ResultadoController;
import com.torneos.view.ResultadoView;
import com.torneos.view.PosicionesView;
import com.torneos.controller.PosicionesController;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class MenuPrincipalView {

    public void mostrar(Stage escenario) {

        // Título principal
        Label titulo = new Label("TORNEOS DEPORTIVOS");

        titulo.setStyle(
                "-fx-font-size: 30px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label("PANEL DE ADMINISTRACIÓN");

        subtitulo.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-text-fill: #B8CBE5;"
        );

        // Botones del menú
        Button botonEquipos = crearBoton("Gestionar equipos");
        Button botonJugadores = crearBoton("Gestionar jugadores");
        Button botonTorneos = crearBoton("Gestionar torneos");

        Button botonPartidos = crearBoton("Gestionar partidos");
        botonPartidos.setOnAction(event -> {
            PartidoView vista = new PartidoView();
            vista.mostrar(escenario);
            new PartidoController(vista, escenario);
        });

        Button botonResultados = crearBoton("Registrar resultados");
        botonResultados.setOnAction(event -> {
            ResultadoView vista = new ResultadoView();
            vista.mostrar(escenario);
            new ResultadoController(vista, escenario);
        });

        Button botonPosiciones = crearBoton("Consultar posiciones");
        botonPosiciones.setOnAction(event -> {

            PosicionesView vista = new PosicionesView();

            vista.mostrar(escenario);

            new PosicionesController(vista, escenario);
        });

        Button botonCerrarSesion = new Button("CERRAR SESIÓN");
        botonCerrarSesion.setPrefWidth(300);
        botonCerrarSesion.setPrefHeight(42);
        botonCerrarSesion.setStyle(
                "-fx-background-color: #A83240;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;"
        );

        // Acción: gestionar equipos
        botonEquipos.setOnAction(event -> {

            EquipoView vista = new EquipoView();

            vista.mostrar(escenario);

            new EquipoController(vista, escenario);

        });

        // Acción: gestionar jugadores
        botonJugadores.setOnAction(event -> {

            JugadorView vista = new JugadorView();

            vista.mostrar(escenario);

            new JugadorController(vista, escenario);

        });

        // Acción: gestionar torneos
        botonTorneos.setOnAction(event -> {

            TorneoView vista = new TorneoView();

            vista.mostrar(escenario);

            new TorneoController(vista, escenario);

        });

        // Acción: cerrar sesión
        botonCerrarSesion.setOnAction(event -> {

            LoginView login = new LoginView();

            login.mostrar(escenario);

        });

        // Panel de opciones
        VBox panel = new VBox(
                12,
                botonEquipos,
                botonJugadores,
                botonTorneos,
                botonPartidos,
                botonResultados,
                botonPosiciones,
                botonCerrarSesion
        );

        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(25));
        panel.setMaxWidth(360);

        panel.setStyle(
                "-fx-background-color: #1C3152;" +
                        "-fx-background-radius: 12px;"
        );

        // Contenedor principal
        VBox contenedor = new VBox(
                25,
                titulo,
                subtitulo,
                panel
        );

        contenedor.setAlignment(Pos.CENTER);
        contenedor.setPadding(new Insets(30));

        contenedor.setStyle(
                "-fx-background-color: #101D35;"
        );

        // Escena
        Scene escena = new Scene(contenedor);

        escenario.setTitle("Menú principal - Torneos Deportivos");
        escenario.setScene(escena);
        escenario.show();

        Platform.runLater(() -> {

            Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();

            escenario.setX(pantalla.getMinX());
            escenario.setY(pantalla.getMinY());
            escenario.setWidth(pantalla.getWidth());
            escenario.setHeight(pantalla.getHeight());

        });
    }

    // Método para crear los botones con el mismo diseño

    private Button crearBoton(String texto) {

        Button boton = new Button(texto);

        boton.setPrefWidth(300);
        boton.setPrefHeight(42);

        boton.setStyle(
                "-fx-background-color: #DCE5EF;" +
                        "-fx-text-fill: #20334D;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;"
        );

        return boton;
    }

}
