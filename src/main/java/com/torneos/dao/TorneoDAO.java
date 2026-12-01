package com.torneos.dao;

import com.torneos.database.ConexionBD;
import com.torneos.model.Torneo;
import com.torneos.model.Equipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;


public class TorneoDAO {

    // Registrar torneo
    public boolean registrarTorneo(
            String nombre,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin,
            String formato,
            String estado) {

        String sql = "INSERT INTO torneo " +
                "(nombre, fecha_inicio, fecha_fin, formato, estado) " +
                "VALUES (?, ?, ?, ?, ?)";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setString(1, nombre);
                consulta.setDate(2, Date.valueOf(fechaInicio));
                consulta.setDate(3, Date.valueOf(fechaFin));
                consulta.setString(4, formato);
                consulta.setString(5, estado);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar torneo: " + e.getMessage());
            return false;
        }
    }


    // Registrar torneo junto con sus equipos participantes
    public int registrarTorneoConEquipos(
            String nombre,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin,
            String formato,
            String estado,
            List<Integer> equiposSeleccionados) {

        if (equiposSeleccionados == null || equiposSeleccionados.size() < 2) {
            return -1;
        }

        String sqlTorneo = "INSERT INTO torneo " +
                "(nombre, fecha_inicio, fecha_fin, formato, estado) " +
                "VALUES (?, ?, ?, ?, ?)";

        String sqlEquipos = "INSERT INTO torneo_equipo " +
                "(id_torneo, id_equipo) VALUES (?, ?)";

        Connection conexion = null;
        boolean autoCommitAnterior = true;

        try {
            conexion = ConexionBD.obtenerConexion();

            autoCommitAnterior = conexion.getAutoCommit();
            conexion.setAutoCommit(false);

            int idTorneo;

            // Registrar el torneo
            try (PreparedStatement consulta = conexion.prepareStatement(
                    sqlTorneo,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {

                consulta.setString(1, nombre);
                consulta.setDate(2, Date.valueOf(fechaInicio));
                consulta.setDate(3, Date.valueOf(fechaFin));
                consulta.setString(4, formato);
                consulta.setString(5, estado);

                consulta.executeUpdate();

                try (ResultSet resultado = consulta.getGeneratedKeys()) {
                    if (!resultado.next()) {
                        throw new SQLException("No se pudo obtener el ID del torneo.");
                    }

                    idTorneo = resultado.getInt(1);
                }
            }

            // Registrar los equipos participantes
            try (PreparedStatement consultaEquipos =
                         conexion.prepareStatement(sqlEquipos)) {

                for (Integer idEquipo : equiposSeleccionados) {
                    consultaEquipos.setInt(1, idTorneo);
                    consultaEquipos.setInt(2, idEquipo);
                    consultaEquipos.addBatch();
                }

                consultaEquipos.executeBatch();
            }

            conexion.commit();
            return idTorneo;

        } catch (SQLException e) {

            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    System.out.println("Error al deshacer operación: "
                            + errorRollback.getMessage());
                }
            }

            System.out.println("Error al registrar torneo con equipos: "
                    + e.getMessage());

            return -1;

        } finally {

            if (conexion != null) {
                try {
                    conexion.setAutoCommit(autoCommitAnterior);
                } catch (SQLException e) {
                    System.out.println("Error al restaurar conexión: "
                            + e.getMessage());
                }
            }
        }
    }


    public Torneo consultarTorneoPorId(int idTorneo) {

        String sql = "SELECT * FROM torneo WHERE id_torneo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, idTorneo);

                try (ResultSet resultado = consulta.executeQuery()) {

                    if (resultado.next()) {
                        return new Torneo(
                                resultado.getInt("id_torneo"),
                                resultado.getString("nombre"),
                                resultado.getDate("fecha_inicio").toLocalDate(),
                                resultado.getDate("fecha_fin").toLocalDate(),
                                resultado.getString("formato"),
                                resultado.getString("estado")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar torneo: " + e.getMessage());
        }

        return null;
    }


    public List<Equipo> consultarEquiposPorTorneo(int idTorneo) {

        List<Equipo> equipos = new ArrayList<>();

        String sql = "SELECT e.* FROM equipo e " +
                "INNER JOIN torneo_equipo te ON e.id_equipo = te.id_equipo " +
                "WHERE te.id_torneo = ? ORDER BY e.id_equipo";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, idTorneo);

                try (ResultSet resultado = consulta.executeQuery()) {

                    while (resultado.next()) {

                        Equipo equipo = new Equipo(
                                resultado.getInt("id_equipo"),
                                resultado.getString("nombre"),
                                resultado.getString("ciudad"),
                                resultado.getString("entrenador")
                        );

                        equipos.add(equipo);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al consultar equipos del torneo: " + e.getMessage()
            );
        }

        return equipos;
    }



    // Consultar todos los torneos
    public List<Torneo> consultarTorneos() {

        List<Torneo> torneos = new ArrayList<>();

        String sql = "SELECT * FROM torneo";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Torneo torneo = new Torneo(
                            resultado.getInt("id_torneo"),
                            resultado.getString("nombre"),
                            resultado.getDate("fecha_inicio").toLocalDate(),
                            resultado.getDate("fecha_fin").toLocalDate(),
                            resultado.getString("formato"),
                            resultado.getString("estado")
                    );

                    torneos.add(torneo);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar torneos: " + e.getMessage());
        }

        return torneos;
    }

    // Actualizar torneo
    public boolean actualizarTorneo(
            int idTorneo,
            String nombre,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin,
            String formato,
            String estado) {

        String sql = "UPDATE torneo SET " +
                "nombre = ?, fecha_inicio = ?, fecha_fin = ?, " +
                "formato = ?, estado = ? " +
                "WHERE id_torneo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setString(1, nombre);
                consulta.setDate(2, Date.valueOf(fechaInicio));
                consulta.setDate(3, Date.valueOf(fechaFin));
                consulta.setString(4, formato);
                consulta.setString(5, estado);
                consulta.setInt(6, idTorneo);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar torneo: " + e.getMessage());
            return false;
        }
    }

    // Actualizar estado del torneo
    public boolean actualizarEstado(int idTorneo, String estado) {

        String sql = "UPDATE torneo SET estado = ? WHERE id_torneo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setString(1, estado);
                consulta.setInt(2, idTorneo);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar estado del torneo: "
                    + e.getMessage());
            return false;
        }
    }

    // Eliminar torneo
    public boolean eliminarTorneo(int idTorneo) {

        String sql = "DELETE FROM torneo WHERE id_torneo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idTorneo);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar torneo: " + e.getMessage());
            return false;
        }
    }
}
