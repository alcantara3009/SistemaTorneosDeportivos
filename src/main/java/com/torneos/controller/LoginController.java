package com.torneos.controller;

import com.torneos.dao.UsuarioDAO;
import com.torneos.model.Usuario;
import com.torneos.util.Encriptador;

import java.sql.SQLException;

public class LoginController {

    private UsuarioDAO usuarioDAO;

    public LoginController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public boolean iniciarSesion(String correo, String contrasena) {

        try {
            // Buscar al usuario por correo
            Usuario usuario = usuarioDAO.buscarPorCorreo(correo);

            // Comprobar si existe
            if (usuario == null) {
                return false;
            }

            // Generar el hash SHA-1 de la contraseña ingresada
            String contrasenaSHA1 = Encriptador.generarSHA1(contrasena);

            // Comparar la contraseña ingresada con la almacenada
            return contrasenaSHA1.equals(usuario.getContrasena());

        } catch (Exception e) {
            System.out.println("Error al iniciar sesión: " + e.getMessage());
            return false;
        }
    }
}
