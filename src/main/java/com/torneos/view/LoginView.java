
package com.torneos.view;

import com.torneos.controller.LoginController;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class LoginView {

    private TextField campoCorreo;
    private PasswordField campoContrasena;
    private Button botonIniciarSesion;

    private LoginController loginController;

    public LoginView() {
        loginController = new LoginController();
    }

    public void mostrar(Stage escenario) {

        // Título principal
        Label titulo = new Label("TORNEOS DEPORTIVOS");
        titulo.setStyle(
                "-fx-font-size: 30px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label("SISTEMA DE ADMINISTRACIÓN");
        subtitulo.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-text-fill: #B8CBE5;"
        );

        // Título del formulario
        Label tituloLogin = new Label("INICIAR SESIÓN");
        tituloLogin.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        // Campo de correo
        campoCorreo = new TextField();
        campoCorreo.setPromptText("Ingresa tu correo");
        campoCorreo.setMaxWidth(320);
        campoCorreo.setPrefHeight(40);

        // Campo de contraseña
        campoContrasena = new PasswordField();
        campoContrasena.setPromptText("Ingresa tu contraseña");
        campoContrasena.setMaxWidth(320);
        campoContrasena.setPrefHeight(40);

        // Botón
        botonIniciarSesion = new Button("INICIAR SESIÓN");
        botonIniciarSesion.setPrefWidth(320);
        botonIniciarSesion.setPrefHeight(42);

        botonIniciarSesion.setStyle(
                "-fx-background-color: #2878D0;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;"
        );

        // Mensaje
        Label mensaje = new Label();
        mensaje.setStyle(
                "-fx-text-fill: #FF7777;" +
                        "-fx-font-size: 13px;"
        );

        // Acción del botón
        botonIniciarSesion.setOnAction(event -> {

            String correo = campoCorreo.getText();
            String contrasena = campoContrasena.getText();

            if (correo.isBlank() || contrasena.isBlank()) {
                mensaje.setText("Completa todos los campos.");
                return;
            }

            boolean acceso = loginController.iniciarSesion(
                    correo,
                    contrasena
            );

            if (acceso) {

                MenuPrincipalView menu = new MenuPrincipalView();

                menu.mostrar(
                        (Stage) botonIniciarSesion.getScene().getWindow()
                );

            } else {

                mensaje.setText("Correo o contraseña incorrectos.");
            }
        });

        // Formulario central
        VBox formulario = new VBox(
                12,
                tituloLogin,
                campoCorreo,
                campoContrasena,
                botonIniciarSesion,
                mensaje
        );

        formulario.setAlignment(Pos.CENTER);
        formulario.setPadding(new Insets(30));
        formulario.setMaxWidth(400);

        formulario.setStyle(
                "-fx-background-color: #1C3152;" +
                        "-fx-background-radius: 12px;"
        );

        // Contenedor principal
        VBox contenedor = new VBox(
                20,
                titulo,
                subtitulo,
                formulario
        );

        contenedor.setAlignment(Pos.CENTER);
        contenedor.setPadding(new Insets(30));

        contenedor.setStyle(
                "-fx-background-color: #101D35;"
        );

        // Escena
        Scene escena = new Scene(contenedor);

        escenario.setTitle("Sistema de Administración de Torneos Deportivos");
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
}
