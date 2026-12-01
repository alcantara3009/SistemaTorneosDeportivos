package com.torneos.controller;

import com.torneos.dao.EquipoDAO;
import com.torneos.model.Equipo;
import com.torneos.view.EquipoView;
import com.torneos.view.MenuPrincipalView;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

public class EquipoController {

    private EquipoView vista;
    private EquipoDAO equipoDAO;
    private Stage escenario;

    private boolean modoActualizar = false;

    public EquipoController(EquipoView vista, Stage escenario) {

        this.vista = vista;
        this.escenario = escenario;
        this.equipoDAO = new EquipoDAO();

        inicializar();
    }

    private void inicializar() {

        cargarEquipos();

        // Registrar equipo
        vista.getBotonRegistrar().setOnAction(event -> {

            modoActualizar = false;

            vista.limpiarFormulario();
            vista.mostrarFormulario(true);
        });

        // Actualizar equipo
        vista.getBotonActualizar().setOnAction(event -> {

            Equipo seleccionado = obtenerSeleccionado();

            if (seleccionado == null) {
                mostrarMensaje(
                        Alert.AlertType.WARNING,
                        "Selecciona un equipo de la tabla."
                );
                return;
            }

            modoActualizar = true;

            vista.getCampoNombre().setText(seleccionado.getNombre());
            vista.getCampoCiudad().setText(seleccionado.getCiudad());
            vista.getCampoEntrenador().setText(seleccionado.getEntrenador());

            vista.mostrarFormulario(true);
        });

        // Guardar formulario
        vista.getBotonGuardar().setOnAction(event -> guardarEquipo());

        // Cancelar formulario
        vista.getBotonCancelar().setOnAction(event -> {

            vista.limpiarFormulario();
            vista.mostrarFormulario(false);
        });

        // Eliminar equipo
        vista.getBotonEliminar().setOnAction(event -> eliminarEquipo());

        // Limpiar selección
        vista.getBotonLimpiar().setOnAction(event -> {

            vista.getTablaEquipos().getSelectionModel().clearSelection();
            vista.limpiarFormulario();
            vista.mostrarFormulario(false);
        });

        // Regresar al menú
        vista.getBotonRegresar().setOnAction(event -> {

            MenuPrincipalView menu = new MenuPrincipalView();
            menu.mostrar(escenario);
        });
    }

    private void cargarEquipos() {

        vista.getTablaEquipos().setItems(
                FXCollections.observableArrayList(
                        equipoDAO.consultarEquipos()
                )
        );
    }

    private Equipo obtenerSeleccionado() {

        return vista.getTablaEquipos()
                .getSelectionModel()
                .getSelectedItem();
    }

    private void guardarEquipo() {

        String nombre = vista.getCampoNombre().getText();
        String ciudad = vista.getCampoCiudad().getText();
        String entrenador = vista.getCampoEntrenador().getText();

        if (nombre.isBlank() || ciudad.isBlank() || entrenador.isBlank()) {

            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Completa todos los campos."
            );

            return;
        }

        boolean resultado;

        if (modoActualizar) {

            Equipo seleccionado = obtenerSeleccionado();

            if (seleccionado == null) {
                mostrarMensaje(
                        Alert.AlertType.WARNING,
                        "Selecciona un equipo."
                );
                return;
            }

            resultado = equipoDAO.actualizarEquipo(
                    seleccionado.getIdEquipo(),
                    nombre,
                    ciudad,
                    entrenador
            );

        } else {

            resultado = equipoDAO.registrarEquipo(
                    nombre,
                    ciudad,
                    entrenador
            );
        }

        if (resultado) {

            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    modoActualizar
                            ? "Equipo actualizado correctamente."
                            : "Equipo registrado correctamente."
            );

            cargarEquipos();

            vista.limpiarFormulario();
            vista.mostrarFormulario(false);

        } else {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "No se pudo guardar la información del equipo."
            );
        }
    }

    private void eliminarEquipo() {

        Equipo seleccionado = obtenerSeleccionado();

        if (seleccionado == null) {

            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Selecciona un equipo de la tabla."
            );

            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Eliminar equipo");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Estás seguro de eliminar a " +
                        seleccionado.getNombre() + "?"
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() &&
                respuesta.get() == ButtonType.OK) {

            boolean eliminado = equipoDAO.eliminarEquipo(
                    seleccionado.getIdEquipo()
            );

            if (eliminado) {

                mostrarMensaje(
                        Alert.AlertType.INFORMATION,
                        "Equipo eliminado correctamente."
                );

                cargarEquipos();

            } else {

                mostrarMensaje(
                        Alert.AlertType.ERROR,
                        "No se pudo eliminar el equipo. Puede tener jugadores o torneos relacionados."
                );
            }
        }
    }

    private void mostrarMensaje(Alert.AlertType tipo, String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle("Gestión de equipos");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
