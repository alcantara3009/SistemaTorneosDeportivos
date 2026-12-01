package com.torneos.controller;

import com.torneos.dao.PartidoDAO;
import com.torneos.model.Partido;
import com.torneos.view.PartidoView;
import com.torneos.view.MenuPrincipalView;

import javafx.collections.FXCollections;
import javafx.stage.Stage;

import java.util.List;

public class PartidoController {

    private PartidoView vista;
    private PartidoDAO partidoDAO;
    private Stage escenario;

    public PartidoController(PartidoView vista, Stage escenario) {

        this.vista = vista;
        this.escenario = escenario;
        this.partidoDAO = new PartidoDAO();

        inicializarEventos();
        cargarPartidos();
    }

    private void inicializarEventos() {

        vista.getBotonActualizar().setOnAction(event -> {
            cargarPartidos();
        });

        vista.getBotonRegresar().setOnAction(event -> {

            MenuPrincipalView menu = new MenuPrincipalView();
            menu.mostrar(escenario);

        });
    }

    private void cargarPartidos() {

        List<Partido> partidos = partidoDAO.consultarPartidos();

        vista.getTablaPartidos().setItems(
                FXCollections.observableArrayList(partidos)
        );
    }
}
