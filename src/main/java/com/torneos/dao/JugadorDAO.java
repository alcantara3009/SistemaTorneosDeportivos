package com.torneos.dao;

import com.torneos.database.ConexionBD;
import com.torneos.model.Jugador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JugadorDAO {

    // Registrar jugador
    public boolean registrarJugador(
            int idEquipo,
            String nombre,
            int numeroCamiseta,
            String posicion) {

        String sql = "INSERT INTO jugador " +
                "(id_equipo, nombre, numero_camiseta, posicion) " +
                "VALUES (?, ?, ?, ?)";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idEquipo);
                consulta.setString(2, nombre);
                consulta.setInt(3, numeroCamiseta);
                consulta.setString(4, posicion);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar jugador: " + e.getMessage());
            return false;
        }
    }

    // Consultar todos los jugadores
    public List<Jugador> consultarJugadores() {

        List<Jugador> jugadores = new ArrayList<>();

        String sql = "select j.*,e.nombre as nombre_equipo from jugador j\n" +
                "join equipo e on j.id_equipo = e.id_equipo;";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Jugador jugador = new Jugador(
                            resultado.getInt("id_jugador"),
                            resultado.getInt("id_equipo"),
                            resultado.getString("nombre"),
                            resultado.getInt("numero_camiseta"),
                            resultado.getString("posicion"),
                            resultado.getString("nombre_equipo")
                    );

                    jugadores.add(jugador);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar jugadores: " + e.getMessage());
        }

        return jugadores;
    }

    // Actualizar jugador
    public boolean actualizarJugador(
            int idJugador,
            int idEquipo,
            String nombre,
            int numeroCamiseta,
            String posicion) {

        String sql = "UPDATE jugador SET " +
                "id_equipo = ?, nombre = ?, numero_camiseta = ?, posicion = ? " +
                "WHERE id_jugador = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idEquipo);
                consulta.setString(2, nombre);
                consulta.setInt(3, numeroCamiseta);
                consulta.setString(4, posicion);
                consulta.setInt(5, idJugador);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar jugador: " + e.getMessage());
            return false;
        }
    }

    // Eliminar jugador
    public boolean eliminarJugador(int idJugador) {

        String sql = "DELETE FROM jugador WHERE id_jugador = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql)) {

                consulta.setInt(1, idJugador);

                return consulta.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar jugador: " + e.getMessage());
            return false;
        }
    }

    // Consultar equipos disponibles
    public List<String> consultarEquipos() {

        List<String> equipos = new ArrayList<>();

        String sql = "SELECT id_equipo, nombre FROM equipo ORDER BY nombre";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta =
                         conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    equipos.add(
                            resultado.getInt("id_equipo") +
                                    " - " +
                                    resultado.getString("nombre")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar equipos: " + e.getMessage());
        }

        return equipos;
    }
}
