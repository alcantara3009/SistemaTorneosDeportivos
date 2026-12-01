package com.torneos.controller;

import com.torneos.dao.TorneoDAO;
import com.torneos.dao.EquipoDAO;
import com.torneos.model.Torneo;
import com.torneos.model.Equipo;
import com.torneos.view.TorneoView;
import com.torneos.view.MenuPrincipalView;
import com.torneos.factory.TorneoFactory;
import com.torneos.strategy.EstrategiaCalendario;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

public class TorneoController {

    private TorneoView vista;
    private TorneoDAO torneoDAO;
    private EquipoDAO equipoDAO;
    private Stage escenario;

    private int idTorneoSeleccionado;
    private boolean modoActualizar;

    public TorneoController(TorneoView vista, Stage escenario) {

        this.vista = vista;
        this.escenario = escenario;

        this.torneoDAO = new TorneoDAO();
        this.equipoDAO = new EquipoDAO();

        inicializarEventos();
        cargarTorneos();
        cargarEquipos();
    }

    private void inicializarEventos() {

        vista.getBotonRegistrar().setOnAction(e -> {
            modoActualizar = false;
            vista.limpiarFormulario();
            vista.mostrarPanelEquiposInscritos(false);
            vista.mostrarScrollFormulario(true);
        });

        vista.getBotonActualizar().setOnAction(e -> seleccionarParaActualizar());

        vista.getBotonEliminar().setOnAction(e -> eliminarTorneo());

        vista.getBotonLimpiar().setOnAction(e -> {
            vista.getTablaTorneos().getSelectionModel().clearSelection();
            vista.limpiarFormulario();
            vista.mostrarScrollFormulario(false);
            vista.mostrarPanelEquiposInscritos(true);
        });

        vista.getTablaTorneos()
                .getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    if (seleccionado == null) {

                        vista.mostrarEquiposInscritos(null, new ArrayList<>());

                    } else {

                        List<Equipo> equiposInscritos =
                                torneoDAO.consultarEquiposPorTorneo(
                                        seleccionado.getIdTorneo()
                                );

                        vista.mostrarEquiposInscritos(
                                seleccionado,
                                equiposInscritos
                        );
                    }
                });

        vista.getBotonGuardar().setOnAction(e -> guardarTorneo());

        vista.getBotonCancelar().setOnAction(e -> {
            vista.limpiarFormulario();
            vista.mostrarScrollFormulario(false);
            vista.mostrarPanelEquiposInscritos(true);
        });

        vista.getBotonRegresar().setOnAction(e -> {
            MenuPrincipalView menu = new MenuPrincipalView();
            menu.mostrar(escenario);
        });
    }

    private void cargarTorneos() {

        List<Torneo> torneos = torneoDAO.consultarTorneos();

        vista.getTablaTorneos().setItems(
                FXCollections.observableArrayList(torneos)
        );
    }

    private void cargarEquipos() {

        List<Equipo> equipos = equipoDAO.consultarEquipos();

        vista.getListaEquipos().setItems(
                FXCollections.observableArrayList(equipos)
        );
    }



    private void guardarTorneo() {

        String nombre = vista.getCampoNombre().getText().trim();

        LocalDate fechaInicio = vista.getCampoFechaInicio().getValue();
        LocalDate fechaFin = vista.getCampoFechaFin().getValue();

        String formato = vista.getComboFormato().getValue();
        String estado = vista.getComboEstado().getValue();

        if (nombre.isEmpty() || fechaInicio == null || fechaFin == null
                || formato == null || estado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campos incompletos",
                    "Completa todos los campos del formulario."
            );
            return;
        }

        if (fechaFin.isBefore(fechaInicio)) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Fechas inválidas",
                    "La fecha de finalización no puede ser anterior a la fecha de inicio."
            );
            return;
        }

        boolean resultado;

        if (modoActualizar) {

            resultado = torneoDAO.actualizarTorneo(
                    idTorneoSeleccionado,
                    nombre,
                    fechaInicio,
                    fechaFin,
                    formato,
                    estado
            );

        } else {

            List<Integer> idsEquipos = new ArrayList<>();

            for (Equipo equipo : vista.getEquiposSeleccionados()) {
                idsEquipos.add(equipo.getIdEquipo());
            }

            if (idsEquipos.size() < 2) {

                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Equipos insuficientes",
                        "Debes seleccionar al menos dos equipos para crear un torneo."
                );
                return;
            }

            int idTorneo = torneoDAO.registrarTorneoConEquipos(
                    nombre,
                    fechaInicio,
                    fechaFin,
                    formato,
                    estado,
                    idsEquipos
            );

            resultado = idTorneo != -1;

            if (resultado) {

                EstrategiaCalendario estrategia =
                        TorneoFactory.crearEstrategia(formato);

                if (estrategia == null) {

                    mostrarAlerta(
                            Alert.AlertType.ERROR,
                            "Formato no válido",
                            "No se encontró una estrategia para este formato."
                    );
                    return;
                }

                estrategia.generarCalendario(
                        idTorneo,
                        vista.getEquiposSeleccionados()
                );
            }
        }

        if (resultado) {

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Operación exitosa",
                    modoActualizar
                            ? "Torneo actualizado correctamente."
                            : "Torneo, equipos participantes y calendario registrados correctamente."
            );

            cargarTorneos();
            vista.limpiarFormulario();
            vista.mostrarScrollFormulario(false);
            vista.mostrarPanelEquiposInscritos(true);
            modoActualizar = false;

        } else {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo guardar el torneo."
            );
        }
    }



    private void seleccionarParaActualizar() {

        Torneo torneo = vista.getTablaTorneos()
                .getSelectionModel().getSelectedItem();

        if (torneo == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un torneo de la tabla."
            );
            return;
        }

        modoActualizar = true;
        idTorneoSeleccionado = torneo.getIdTorneo();

        vista.getCampoNombre().setText(torneo.getNombre());

        vista.getCampoFechaInicio().setValue(torneo.getFechaInicio());
        vista.getCampoFechaFin().setValue(torneo.getFechaFin());

        vista.getComboFormato().setValue(torneo.getFormato());
        vista.getComboEstado().setValue(torneo.getEstado());

        vista.mostrarScrollFormulario(true);
    }

    private void eliminarTorneo() {

        Torneo torneo = vista.getTablaTorneos()
                .getSelectionModel().getSelectedItem();

        if (torneo == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un torneo de la tabla."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar torneo");

        confirmacion.setContentText(
                "¿Estás seguro de eliminar el torneo "
                        + torneo.getNombre() + "?"
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            boolean eliminado = torneoDAO.eliminarTorneo(
                    torneo.getIdTorneo()
            );

            if (eliminado) {

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Operación exitosa",
                        "Torneo eliminado correctamente."
                );

                cargarTorneos();

            } else {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No se pudo eliminar el torneo. Comprueba si tiene jornadas o partidos asociados."
                );
            }
        }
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
