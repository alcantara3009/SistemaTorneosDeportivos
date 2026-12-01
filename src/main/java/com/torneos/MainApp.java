
package com.torneos;

import com.torneos.database.ConexionBD;
import com.torneos.view.LoginView;

import java.sql.Connection;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        LoginView loginView = new LoginView();

        loginView.mostrar(stage);

        stage.setMaximized(true);
    }

    public static void main(String[] args) {

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            if (conexion != null && !conexion.isClosed()) {
                System.out.println("Conexion con MySQL exitosa.");
            }

        } catch (SQLException e) {
            System.out.println("Error al conectar con MySQL:");
            e.printStackTrace();
        }

        launch(args);
    }
}
