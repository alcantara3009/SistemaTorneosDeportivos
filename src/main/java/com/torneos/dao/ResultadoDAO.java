package com.torneos.dao;

import com.torneos.database.ConexionBD;
import com.torneos.model.Resultado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ResultadoDAO {

    public boolean registrarResultado(
            int idPartido,
            int golesLocal,
            int golesVisitante) {

        String sql = "INSERT INTO resultado " +
                "(id_partido, goles_local, goles_visitante, fecha_registro) " +
                "VALUES (?, ?, ?, ?)";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idPartido);
                consulta.setInt(2, golesLocal);
                consulta.setInt(3, golesVisitante);
                consulta.setTimestamp(4, new Timestamp(System.currentTimeMillis()));

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar resultado: " + e.getMessage());
            return false;
        }
    }

    public List<Resultado> consultarResultados() {

        List<Resultado> resultados = new ArrayList<>();

        String sql = "SELECT r.*, " +
                "t.nombre AS nombre_torneo, " +
                "el.nombre AS nombre_equipo_local, " +
                "ev.nombre AS nombre_equipo_visitante " +
                "FROM resultado r " +
                "INNER JOIN partido p ON r.id_partido = p.id_partido " +
                "INNER JOIN jornada j ON p.id_jornada = j.id_jornada " +
                "INNER JOIN torneo t ON j.id_torneo = t.id_torneo " +
                "INNER JOIN equipo el ON p.id_equipo_local = el.id_equipo " +
                "INNER JOIN equipo ev ON p.id_equipo_visitante = ev.id_equipo " +
                "ORDER BY r.id_resultado";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Resultado registro = new Resultado(
                            resultado.getInt("id_resultado"),
                            resultado.getInt("id_partido"),
                            resultado.getInt("goles_local"),
                            resultado.getInt("goles_visitante"),
                            resultado.getTimestamp("fecha_registro").toLocalDateTime()
                    );

                    registro.setNombreTorneo(
                            resultado.getString("nombre_torneo")
                    );

                    registro.setNombreEquipoLocal(
                            resultado.getString("nombre_equipo_local")
                    );

                    registro.setNombreEquipoVisitante(
                            resultado.getString("nombre_equipo_visitante")
                    );

                    resultados.add(registro);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar resultados: " + e.getMessage());
        }

        return resultados;
    }


    public Resultado consultarResultadoPorPartido(int idPartido) {

        String sql = "SELECT * FROM resultado WHERE id_partido = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, idPartido);

                try (ResultSet resultado = consulta.executeQuery()) {

                    if (resultado.next()) {

                        return new Resultado(
                                resultado.getInt("id_resultado"),
                                resultado.getInt("id_partido"),
                                resultado.getInt("goles_local"),
                                resultado.getInt("goles_visitante"),
                                resultado.getTimestamp("fecha_registro").toLocalDateTime()
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al consultar resultado del partido: " + e.getMessage()
            );
        }

        return null;
    }


    public boolean actualizarResultado(
            int idResultado,
            int golesLocal,
            int golesVisitante) {

        String sql = "UPDATE resultado SET goles_local = ?, " +
                "goles_visitante = ? WHERE id_resultado = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, golesLocal);
                consulta.setInt(2, golesVisitante);
                consulta.setInt(3, idResultado);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar resultado: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarResultado(int idResultado) {

        String sql = "DELETE FROM resultado WHERE id_resultado = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idResultado);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar resultado: " + e.getMessage());
            return false;
        }
    }
}