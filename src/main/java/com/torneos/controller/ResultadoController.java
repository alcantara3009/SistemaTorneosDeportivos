package com.torneos.controller;

import com.torneos.dao.ResultadoDAO;
import com.torneos.dao.PartidoDAO;
import com.torneos.dao.EquipoDAO;
import com.torneos.model.Resultado;
import com.torneos.model.Partido;
import com.torneos.model.Equipo;
import com.torneos.view.ResultadoView;
import com.torneos.view.MenuPrincipalView;
import com.torneos.model.Torneo;
import com.torneos.strategy.EliminacionDirectaStrategy;
import com.torneos.dao.TorneoDAO;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.util.StringConverter;
import javafx.stage.Stage;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class ResultadoController {

    private ResultadoView vista;
    private ResultadoDAO resultadoDAO;
    private PartidoDAO partidoDAO;
    private TorneoDAO torneoDAO;
    private EquipoDAO equipoDAO;
    private Stage escenario;

    private boolean modoActualizar = false;
    private int idResultadoActualizar;

    private Map<Integer, String> nombresEquipos = new HashMap<>();

    public ResultadoController(ResultadoView vista, Stage escenario) {

        this.vista = vista;
        this.escenario = escenario;

        resultadoDAO = new ResultadoDAO();
        partidoDAO = new PartidoDAO();
        torneoDAO = new TorneoDAO();
        equipoDAO = new EquipoDAO();

        cargarNombresEquipos();
        configurarSelectorPartidos();
        inicializarEventos();
        cargarResultados();
    }

    private void cargarNombresEquipos() {

        List<Equipo> equipos = equipoDAO.consultarEquipos();

        nombresEquipos.clear();

        for (Equipo equipo : equipos) {
            nombresEquipos.put(
                    equipo.getIdEquipo(),
                    equipo.getNombre()
            );
        }
    }

    private void configurarSelectorPartidos() {

        vista.getComboPartido().setConverter(
                new StringConverter<Partido>() {

                    @Override
                    public String toString(Partido partido) {

                        if (partido == null) {
                            return "";
                        }

                        String local = nombresEquipos.getOrDefault(
                                partido.getIdEquipoLocal(), "Equipo local"
                        );

                        String visitante = nombresEquipos.getOrDefault(
                                partido.getIdEquipoVisitante(), "Equipo visitante"
                        );

                        return partido.getNombreTorneo()
                                + " | " + local
                                + " vs " + visitante;
                    }

                    @Override
                    public Partido fromString(String texto) {
                        return null;
                    }
                }
        );
    }

    private void inicializarEventos() {

        vista.getBotonRegistrar().setOnAction(event -> {
            registrar();
        });

        vista.getBotonActualizar().setOnAction(event -> {
            actualizar();
        });

        vista.getBotonEliminar().setOnAction(event -> {
            eliminar();
        });

        vista.getBotonLimpiar().setOnAction(event -> {
            limpiar();
        });

        vista.getBotonGuardar().setOnAction(event -> {
            guardar();
        });

        vista.getBotonCancelar().setOnAction(event -> {
            cancelar();
        });

        vista.getBotonRegresar().setOnAction(event -> {

            MenuPrincipalView menu = new MenuPrincipalView();
            menu.mostrar(escenario);

        });
    }

    private void verificarFinTorneo(int idTorneo) {

        boolean todosFinalizados =
                partidoDAO.todosLosPartidosFinalizados(idTorneo);

        if (todosFinalizados) {

            boolean actualizado = torneoDAO.actualizarEstado(
                    idTorneo,
                    "Finalizado"
            );

            if (actualizado) {
                System.out.println(
                        "El torneo " + idTorneo + " ha finalizado."
                );
            }
        }
    }

    private void cargarResultados() {

        List<Resultado> resultados =
                resultadoDAO.consultarResultados();

        vista.getTablaResultados().setItems(
                FXCollections.observableArrayList(resultados)
        );
    }

    private void registrar() {

        modoActualizar = false;

        vista.limpiarFormulario();

        cargarPartidosDisponibles();

        vista.getComboPartido().setDisable(false);

        vista.mostrarFormulario(true);
    }

    private void cargarPartidosDisponibles() {

        List<Partido> partidos = partidoDAO.consultarPartidos();
        List<Resultado> resultados = resultadoDAO.consultarResultados();

        Set<Integer> partidosConResultado = new HashSet<>();

        for (Resultado resultado : resultados) {
            partidosConResultado.add(resultado.getIdPartido());
        }

        List<Partido> disponibles = partidos.stream()
                .filter(partido ->
                        !partidosConResultado.contains(
                                partido.getIdPartido()
                        )
                )
                .toList();

        vista.getComboPartido().setItems(
                FXCollections.observableArrayList(disponibles)
        );
    }

    private void actualizar() {

        Resultado seleccionado = vista.getTablaResultados()
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selecciona un resultado",
                    "Debes seleccionar un resultado de la tabla."
            );
            return;
        }

        modoActualizar = true;

        idResultadoActualizar = seleccionado.getIdResultado();

        List<Partido> partidos = partidoDAO.consultarPartidos();

        vista.getComboPartido().setItems(
                FXCollections.observableArrayList(partidos)
        );

        for (Partido partido : partidos) {

            if (partido.getIdPartido() == seleccionado.getIdPartido()) {
                vista.getComboPartido().getSelectionModel()
                        .select(partido);
                break;
            }
        }

        vista.getComboPartido().setDisable(true);

        vista.getCampoGolesLocal().setText(
                String.valueOf(seleccionado.getGolesLocal())
        );

        vista.getCampoGolesVisitante().setText(
                String.valueOf(seleccionado.getGolesVisitante())
        );

        vista.mostrarFormulario(true);
    }


    private void guardar() {

        Partido partido = vista.getComboPartido()
                .getSelectionModel().getSelectedItem();

        String textoLocal = vista.getCampoGolesLocal().getText().trim();
        String textoVisitante = vista.getCampoGolesVisitante()
                .getText().trim();

        if (partido == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Falta seleccionar un partido",
                    "Selecciona el partido al que pertenece el resultado."
            );
            return;
        }

        if (textoLocal.isEmpty() || textoVisitante.isEmpty()) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campos incompletos",
                    "Debes ingresar los goles de ambos equipos."
            );
            return;
        }

        try {

            int golesLocal = Integer.parseInt(textoLocal);
            int golesVisitante = Integer.parseInt(textoVisitante);

            if (golesLocal < 0 || golesVisitante < 0) {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Valores incorrectos",
                        "Los goles no pueden ser negativos."
                );
                return;
            }

            Torneo torneo = partidoDAO.consultarTorneoPorPartido(
                    partido.getIdPartido()
            );

            if (torneo != null
                    && torneo.getFormato().equalsIgnoreCase("Eliminación directa")
                    && golesLocal == golesVisitante) {

                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Resultado no válido",
                        "En eliminación directa no puede haber empates. Debe existir un ganador."
                );

                return;
            }

            boolean correcto;

            if (modoActualizar) {

                correcto = resultadoDAO.actualizarResultado(
                        idResultadoActualizar,
                        golesLocal,
                        golesVisitante
                );

            } else {

                correcto = resultadoDAO.registrarResultado(
                        partido.getIdPartido(),
                        golesLocal,
                        golesVisitante
                );
            }

            if (correcto) {

                // Avanzar de ronda solamente al registrar un resultado nuevo.

                boolean estadosActualizados =
                        partidoDAO.actualizarEstadosConResultados();

                if (!estadosActualizados) {
                    mostrarAlerta(
                            Alert.AlertType.WARNING,
                            "Resultado guardado",
                            "El resultado se guardó, pero no se pudieron actualizar los estados de los partidos."
                    );
                }

                if (!modoActualizar
                        && torneo != null
                        && torneo.getFormato().equalsIgnoreCase("Eliminación directa")) {

                    EliminacionDirectaStrategy estrategia =
                            new EliminacionDirectaStrategy();

                    estrategia.avanzarRonda(torneo.getIdTorneo());
                }

                if (torneo != null) {
                    verificarFinTorneo(torneo.getIdTorneo());
                }

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Operación exitosa",
                        modoActualizar
                                ? "Resultado actualizado correctamente."
                                : "Resultado registrado correctamente."
                );

                cancelar();
                cargarResultados();

            } else {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No fue posible guardar el resultado."
                );
            }

        } catch (NumberFormatException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Valores incorrectos",
                    "Los goles deben ser números enteros."
            );
        }
    }


    private void eliminar() {

        Resultado seleccionado = vista.getTablaResultados()
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selecciona un resultado",
                    "Debes seleccionar un resultado para eliminarlo."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar resultado");
        confirmacion.setContentText(
                "¿Estás seguro de eliminar este resultado?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            boolean correcto = resultadoDAO.eliminarResultado(
                    seleccionado.getIdResultado()
            );

            if (correcto) {

                cargarResultados();

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Eliminación exitosa",
                        "El resultado fue eliminado."
                );

            } else {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error",
                        "No fue posible eliminar el resultado."
                );
            }
        }
    }

    private void limpiar() {

        vista.getTablaResultados().getSelectionModel()
                .clearSelection();

        cancelar();
    }

    private void cancelar() {

        modoActualizar = false;

        vista.getComboPartido().setDisable(false);

        vista.limpiarFormulario();

        vista.mostrarFormulario(false);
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