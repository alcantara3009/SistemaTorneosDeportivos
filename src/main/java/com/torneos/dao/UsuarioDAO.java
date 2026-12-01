
package com.torneos.dao;

import com.torneos.database.ConexionBD;
import com.torneos.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public Usuario buscarPorCorreo(String correo) {

        String sql = "SELECT * FROM usuario WHERE correo = ?";

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            try (PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setString(1, correo);

                try (ResultSet resultado = consulta.executeQuery()) {

                    if (resultado.next()) {

                        return new Usuario(
                                resultado.getInt("id_usuario"),
                                resultado.getString("nombre"),
                                resultado.getString("correo"),
                                resultado.getString("contrasena")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar usuario: " + e.getMessage());
        }

        return null;
    }
}
