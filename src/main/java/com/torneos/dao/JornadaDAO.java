package com.torneos.dao;

import com.torneos.database.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JornadaDAO {

    // Registrar una jornada
    public int registrarJornada(
            int idTorneo,
            int numero,
            LocalDate fecha) {

        String sql = "INSERT INTO jornada " +
                "(id_torneo, numero, fecha) " +
                "VALUES (?, ?, ?)";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(
                                 sql,
                                 PreparedStatement.RETURN_GENERATED_KEYS)) {

                consulta.setInt(1, idTorneo);
                consulta.setInt(2, numero);
                consulta.setDate(3, Date.valueOf(fecha));

                consulta.executeUpdate();

                try (ResultSet resultado = consulta.getGeneratedKeys()) {

                    if (resultado.next()) {
                        return resultado.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al registrar jornada: " + e.getMessage()
            );
        }

        return -1;
    }


    public List<Integer> consultarJornadasPorTorneo(int idTorneo) {

        List<Integer> jornadas = new java.util.ArrayList<>();

        String sql = "SELECT id_jornada FROM jornada " +
                "WHERE id_torneo = ? ORDER BY numero";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setInt(1, idTorneo);

                try (ResultSet resultado = consulta.executeQuery()) {

                    while (resultado.next()) {
                        jornadas.add(resultado.getInt("id_jornada"));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al consultar jornadas del torneo: " + e.getMessage()
            );
        }

        return jornadas;
    }

}