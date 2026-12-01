package com.torneos.controller;

import com.torneos.dao.PosicionesDAO;
import com.torneos.dao.TorneoDAO;
import com.torneos.model.Posicion;
import com.torneos.model.Torneo;
import com.torneos.view.MenuPrincipalView;
import com.torneos.view.PosicionesView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.util.List;

public class PosicionesController {

    private PosicionesView vista;
    private PosicionesDAO posicionesDAO;
    private TorneoDAO torneoDAO;
    private Stage escenario;

    public PosicionesController(PosicionesView vista, Stage escenario) {

        this.vista = vista;
        this.escenario = escenario;

        this.posicionesDAO = new PosicionesDAO();
        this.torneoDAO = new TorneoDAO();

        inicializarEventos();
        cargarTorneos();
    }

    private void inicializarEventos() {

        vista.getBotonConsultar().setOnAction(event -> consultarPosiciones());

        vista.getBotonRegresar().setOnAction(event -> {

            MenuPrincipalView menu = new MenuPrincipalView();
            menu.mostrar(escenario);
        });
    }

    private void cargarTorneos() {

        List<Torneo> torneos = torneoDAO.consultarTorneos();

        ObservableList<String> nombres =
                FXCollections.observableArrayList();

        for (Torneo torneo : torneos) {

            if ("Liga".equalsIgnoreCase(torneo.getFormato())) {

                nombres.add(
                        torneo.getIdTorneo() + " - " + torneo.getNombre()
                );
            }
        }

        vista.getComboTorneo().setItems(nombres);
    }

    private void consultarPosiciones() {

        String seleccionado = vista.getComboTorneo().getValue();

        if (seleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selecciona un torneo",
                    "Debes seleccionar un torneo para consultar sus posiciones."
            );

            return;
        }

        int idTorneo = Integer.parseInt(
                seleccionado.split(" - ")[0]
        );

        List<Posicion> posiciones =
                posicionesDAO.consultarPosiciones(idTorneo);

        vista.getTablaPosiciones().setItems(
                FXCollections.observableArrayList(posiciones)
        );
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}