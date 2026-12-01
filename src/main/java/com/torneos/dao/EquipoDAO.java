
package com.torneos.dao;

import com.torneos.database.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.torneos.model.Equipo;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAO {

    // Registrar un equipo
    public boolean registrarEquipo(String nombre, String ciudad, String entrenador) {

        String sql = "INSERT INTO equipo (nombre, ciudad, entrenador) VALUES (?, ?, ?)";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            PreparedStatement statement = conexion.prepareStatement(sql);

            statement.setString(1, nombre);
            statement.setString(2, ciudad);
            statement.setString(3, entrenador);

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // Consultar todos los equipos

    public List<Equipo> consultarEquipos() {

        List<Equipo> equipos = new ArrayList<>();

        String sql = "SELECT * FROM equipo";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement statement = conexion.prepareStatement(sql);
                 ResultSet resultado = statement.executeQuery()) {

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

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return equipos;
    }



    // Actualizar un equipo
    public boolean actualizarEquipo(int id, String nombre, String ciudad, String entrenador) {

        String sql = "UPDATE equipo SET nombre = ?, ciudad = ?, entrenador = ? WHERE id_equipo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            PreparedStatement statement = conexion.prepareStatement(sql);

            statement.setString(1, nombre);
            statement.setString(2, ciudad);
            statement.setString(3, entrenador);
            statement.setInt(4, id);

            int filasActualizadas = statement.executeUpdate();

            return filasActualizadas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // Eliminar un equipo
    public boolean eliminarEquipo(int id) {

        String sql = "DELETE FROM equipo WHERE id_equipo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            PreparedStatement statement = conexion.prepareStatement(sql);

            statement.setInt(1, id);

            int filasEliminadas = statement.executeUpdate();

            return filasEliminadas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


}
