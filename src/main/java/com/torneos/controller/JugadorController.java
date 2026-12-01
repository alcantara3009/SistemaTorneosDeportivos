package com.torneos.controller;

import com.torneos.dao.EquipoDAO;
import com.torneos.dao.JugadorDAO;
import com.torneos.model.Equipo;
import com.torneos.model.Jugador;
import com.torneos.view.JugadorView;
import com.torneos.view.MenuPrincipalView;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class JugadorController {

    private JugadorView vista;
    private JugadorDAO jugadorDAO;
    private EquipoDAO equipoDAO;
    private Stage escenario;
    private int idJugadorSeleccionado;
    private boolean modoActualizar;

    public JugadorController(JugadorView vista, Stage escenario) {

        this.vista = vista;
        this.escenario = escenario;

        this.jugadorDAO = new JugadorDAO();
        this.equipoDAO = new EquipoDAO();

        inicializarEventos();
        cargarEquipos();
        cargarJugadores();
    }


    private void inicializarEventos() {

        vista.getBotonRegistrar().setOnAction(e -> {
            modoActualizar = false;
            vista.limpiarFormulario();
            cargarEquipos();
            vista.mostrarFormulario(true);
        });

        vista.getBotonActualizar().setOnAction(e -> seleccionarParaActualizar());

        vista.getBotonEliminar().setOnAction(e -> eliminarJugador());

        vista.getBotonLimpiar().setOnAction(e -> {
            vista.getTablaJugadores().getSelectionModel().clearSelection();
            vista.limpiarFormulario();
            vista.mostrarFormulario(false);
        });

        vista.getBotonGuardar().setOnAction(e -> guardarJugador());

        vista.getBotonCancelar().setOnAction(e -> {
            vista.limpiarFormulario();
            vista.mostrarFormulario(false);
        });

        vista.getBotonRegresar().setOnAction(e -> {
            MenuPrincipalView menu = new MenuPrincipalView();
            menu.mostrar(escenario);
        });
    }


    private void cargarEquipos() {

        List<Equipo> equipos = equipoDAO.consultarEquipos();

        vista.getComboEquipo().setItems(
                FXCollections.observableArrayList(equipos)
        );

        // Mostrar el nombre del equipo en el selector.
        vista.getComboEquipo().setConverter(
                new javafx.util.StringConverter<Equipo>() {

                    @Override
                    public String toString(Equipo equipo) {
                        return equipo == null ? "" : equipo.getNombre();
                    }

                    @Override
                    public Equipo fromString(String texto) {
                        return null;
                    }
                }
        );
    }

    private void cargarJugadores() {

        List<Jugador> jugadores = jugadorDAO.consultarJugadores();

        vista.getTablaJugadores().setItems(
                FXCollections.observableArrayList(jugadores)
        );
    }

    private void guardarJugador() {

        String nombre = vista.getCampoNombre().getText().trim();
        String numeroTexto = vista.getCampoNumero().getText().trim();
        String posicion = vista.getCampoPosicion().getText().trim();
        Equipo equipo = vista.getComboEquipo().getValue();

        if (nombre.isEmpty() || numeroTexto.isEmpty()
                || posicion.isEmpty() || equipo == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campos incompletos",
                    "Completa todos los campos y selecciona un equipo."
            );
            return;
        }

        int numeroCamiseta;

        try {
            numeroCamiseta = Integer.parseInt(numeroTexto);

            if (numeroCamiseta <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Número inválido",
                    "El número de camiseta debe ser un entero positivo."
            );
            return;
        }

        boolean resultado;

        if (modoActualizar) {

            resultado = jugadorDAO.actualizarJugador(
                    idJugadorSeleccionado,
                    equipo.getIdEquipo(),
                    nombre,
                    numeroCamiseta,
                    posicion
            );

        } else {

            resultado = jugadorDAO.registrarJugador(
                    equipo.getIdEquipo(),
                    nombre,
                    numeroCamiseta,
                    posicion
            );
        }

        if (resultado) {

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Operación exitosa",
                    modoActualizar
                            ? "Jugador actualizado correctamente."
                            : "Jugador registrado correctamente."
            );

            cargarJugadores();
            vista.limpiarFormulario();
            vista.mostrarFormulario(false);
            modoActualizar = false;

        } else {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo guardar el jugador."
            );
        }
    }

    private void seleccionarParaActualizar() {

        Jugador jugador = vista.getTablaJugadores()
                .getSelectionModel().getSelectedItem();

        if (jugador == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un jugador de la tabla."
            );
            return;
        }

        modoActualizar = true;
        idJugadorSeleccionado = jugador.getIdJugador();

        cargarEquipos();

        vista.getCampoNombre().setText(jugador.getNombre());
        vista.getCampoNumero().setText(
                String.valueOf(jugador.getNumeroCamiseta())
        );
        vista.getCampoPosicion().setText(jugador.getPosicion());

        for (Equipo equipo : vista.getComboEquipo().getItems()) {

            if (equipo.getIdEquipo() == jugador.getIdEquipo()) {
                vista.getComboEquipo().setValue(equipo);
                break;
            }
        }

        vista.mostrarFormulario(true);
    }

    private void eliminarJugador() {

        Jugador jugador = vista.getTablaJugadores()
                .getSelectionModel().getSelectedItem();

        if (jugador == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un jugador de la tabla."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar jugador");
        confirmacion.setContentText(
                "¿Estás seguro de eliminar a " + jugador.getNombre() + "?"
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            boolean eliminado = jugadorDAO.eliminarJugador(
                    jugador.getIdJugador()
            );

            if (eliminado) {

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Operación exitosa",
                        "Jugador eliminado correctamente."
                );

                cargarJugadores();

            } else {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No se pudo eliminar el jugador."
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
