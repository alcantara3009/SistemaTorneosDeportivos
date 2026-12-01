package com.torneos.dao;

import com.torneos.database.ConexionBD;
import com.torneos.model.Partido;
import com.torneos.model.Torneo;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PartidoDAO {

    public List<Partido> consultarPartidos() {

        List<Partido> partidos = new ArrayList<>();

        String sql = "SELECT p.*, t.nombre AS nombre_torneo, " +
                "j.numero AS numero_jornada, " +
                "el.nombre AS nombre_equipo_local, " +
                "ev.nombre AS nombre_equipo_visitante " +
                "FROM partido p " +
                "INNER JOIN jornada j ON p.id_jornada = j.id_jornada " +
                "INNER JOIN torneo t ON j.id_torneo = t.id_torneo " +
                "INNER JOIN equipo el ON p.id_equipo_local = el.id_equipo " +
                "INNER JOIN equipo ev ON p.id_equipo_visitante = ev.id_equipo " +
                "ORDER BY j.id_torneo, j.numero, p.id_partido";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Partido partido = new Partido(
                            resultado.getInt("id_partido"),
                            resultado.getInt("id_jornada"),
                            resultado.getInt("id_equipo_local"),
                            resultado.getInt("id_equipo_visitante"),
                            resultado.getDate("fecha").toLocalDate(),
                            resultado.getTime("hora").toLocalTime(),
                            resultado.getString("estado")
                    );
                    partido.setNombreTorneo(
                            resultado.getString("nombre_torneo")
                    );

                    partido.setNumeroJornada(
                            resultado.getInt("numero_jornada")
                    );

                    partido.setNombreEquipoLocal(
                            resultado.getString("nombre_equipo_local")
                    );

                    partido.setNombreEquipoVisitante(
                            resultado.getString("nombre_equipo_visitante")
                    );

                    partidos.add(partido);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al consultar partidos: " + e.getMessage()
            );
        }

        return partidos;
    }


    public List<Partido> consultarPartidosPorJornada(int idJornada) {

        List<Partido> partidos = new ArrayList<>();

        String sql = "SELECT * FROM partido WHERE id_jornada = ? ORDER BY id_partido";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, idJornada);

                try (ResultSet resultado = consulta.executeQuery()) {

                    while (resultado.next()) {

                        Partido partido = new Partido(
                                resultado.getInt("id_partido"),
                                resultado.getInt("id_jornada"),
                                resultado.getInt("id_equipo_local"),
                                resultado.getInt("id_equipo_visitante"),
                                resultado.getDate("fecha").toLocalDate(),
                                resultado.getTime("hora").toLocalTime(),
                                resultado.getString("estado")
                        );

                        partidos.add(partido);
                    }
                }

            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al consultar partidos de la jornada: " + e.getMessage()
            );
        }

        return partidos;
    }


    public Torneo consultarTorneoPorPartido(int idPartido) {

        String sql = "SELECT t.* FROM torneo t " +
                "INNER JOIN jornada j ON t.id_torneo = j.id_torneo " +
                "INNER JOIN partido p ON j.id_jornada = p.id_jornada " +
                "WHERE p.id_partido = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, idPartido);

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
            System.out.println(
                    "Error al consultar torneo del partido: " + e.getMessage()
            );
        }

        return null;
    }




    // Registrar un partido
    public boolean registrarPartido(
            int idJornada,
            int idEquipoLocal,
            int idEquipoVisitante,
            java.time.LocalDate fecha,
            java.time.LocalTime hora,
            String estado) {

        String sql = "INSERT INTO partido " +
                "(id_jornada, id_equipo_local, id_equipo_visitante, " +
                "fecha, hora, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idJornada);
                consulta.setInt(2, idEquipoLocal);
                consulta.setInt(3, idEquipoVisitante);
                consulta.setDate(4, java.sql.Date.valueOf(fecha));
                consulta.setTime(5, java.sql.Time.valueOf(hora));
                consulta.setString(6, estado);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al registrar partido: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean actualizarEstado(int idPartido, String estado) {

        String sql = "UPDATE partido SET estado = ? WHERE id_partido = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, estado);
            sentencia.setInt(2, idPartido);

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar estado del partido: " + e.getMessage());
            return false;
        }
    }

    // Marcar como finalizados todos los partidos que tienen resultado
    public boolean actualizarEstadosConResultados() {

        String sql = "UPDATE partido p " +
                "INNER JOIN resultado r ON p.id_partido = r.id_partido " +
                "SET p.estado = 'Finalizado'";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println(
                    "Error al actualizar estados de partidos: " + e.getMessage()
            );
            return false;
        }
    }

    public boolean todosLosPartidosFinalizados(int idTorneo) {

        String sql = "SELECT COUNT(*) AS total, " +
                "SUM(CASE WHEN r.id_resultado IS NOT NULL " +
                "THEN 1 ELSE 0 END) AS finalizados " +
                "FROM partido p " +
                "INNER JOIN jornada j ON p.id_jornada = j.id_jornada " +
                "LEFT JOIN resultado r ON p.id_partido = r.id_partido " +
                "WHERE j.id_torneo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, idTorneo);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    int total = resultado.getInt("total");
                    int finalizados = resultado.getInt("finalizados");

                    return total > 0 && total == finalizados;
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al comprobar partidos finalizados: " + e.getMessage()
            );
        }

        return false;
    }

}