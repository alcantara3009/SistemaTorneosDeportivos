package com.torneos.util;

public class Encriptador {

    public static String generarSHA1(String texto) {

        try {
            java.security.MessageDigest md =
                    java.security.MessageDigest.getInstance("SHA-1");

            byte[] resultado = md.digest(texto.getBytes());

            return java.util.HexFormat.of().formatHex(resultado);

        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al generar SHA-1", e);
        }
    }
}
