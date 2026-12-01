package com.torneos.dao;

import com.torneos.database.ConexionBD;
import com.torneos.model.Posicion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PosicionesDAO {

    public List<Posicion> consultarPosiciones(int idTorneo) {

        Map<Integer, Posicion> posiciones = new HashMap<>();

        String sqlEquipos = """
                SELECT e.id_equipo, e.nombre
                FROM torneo_equipo te
                INNER JOIN equipo e
                    ON te.id_equipo = e.id_equipo
                WHERE te.id_torneo = ?
                """;

        String sqlPartidos = """
                SELECT
                    p.id_equipo_local,
                    p.id_equipo_visitante,
                    r.goles_local,
                    r.goles_visitante
                FROM partido p
                INNER JOIN jornada j
                    ON p.id_jornada = j.id_jornada
                INNER JOIN resultado r
                    ON p.id_partido = r.id_partido
                WHERE j.id_torneo = ?
                """;

        try {
            Connection conexion = ConexionBD.obtenerConexion();

            // Obtener todos los equipos inscritos en el torneo.
            try (PreparedStatement consultaEquipos =
                         conexion.prepareStatement(sqlEquipos)) {

                consultaEquipos.setInt(1, idTorneo);

                try (ResultSet resultado = consultaEquipos.executeQuery()) {

                    while (resultado.next()) {

                        int idEquipo = resultado.getInt("id_equipo");
                        String nombre = resultado.getString("nombre");

                        posiciones.put(
                                idEquipo,
                                new Posicion(nombre)
                        );
                    }
                }
            }

            // Obtener los partidos que ya tienen resultado.
            try (PreparedStatement consultaPartidos =
                         conexion.prepareStatement(sqlPartidos)) {

                consultaPartidos.setInt(1, idTorneo);

                try (ResultSet resultado = consultaPartidos.executeQuery()) {

                    while (resultado.next()) {

                        int idLocal = resultado.getInt("id_equipo_local");
                        int idVisitante = resultado.getInt("id_equipo_visitante");

                        int golesLocal = resultado.getInt("goles_local");
                        int golesVisitante = resultado.getInt("goles_visitante");

                        Posicion local = posiciones.get(idLocal);
                        Posicion visitante = posiciones.get(idVisitante);

                        if (local == null || visitante == null) {
                            continue;
                        }

                        // Estadísticas del equipo local.
                        local.setPartidosJugados(
                                local.getPartidosJugados() + 1
                        );

                        local.setGolesFavor(
                                local.getGolesFavor() + golesLocal
                        );

                        local.setGolesContra(
                                local.getGolesContra() + golesVisitante
                        );

                        // Estadísticas del equipo visitante.
                        visitante.setPartidosJugados(
                                visitante.getPartidosJugados() + 1
                        );

                        visitante.setGolesFavor(
                                visitante.getGolesFavor() + golesVisitante
                        );

                        visitante.setGolesContra(
                                visitante.getGolesContra() + golesLocal
                        );

                        // Determinar ganador o empate.
                        if (golesLocal > golesVisitante) {

                            local.setPartidosGanados(
                                    local.getPartidosGanados() + 1
                            );

                            visitante.setPartidosPerdidos(
                                    visitante.getPartidosPerdidos() + 1
                            );

                            local.setPuntos(local.getPuntos() + 3);

                        } else if (golesLocal < golesVisitante) {

                            visitante.setPartidosGanados(
                                    visitante.getPartidosGanados() + 1
                            );

                            local.setPartidosPerdidos(
                                    local.getPartidosPerdidos() + 1
                            );

                            visitante.setPuntos(
                                    visitante.getPuntos() + 3
                            );

                        } else {

                            local.setPartidosEmpatados(
                                    local.getPartidosEmpatados() + 1
                            );

                            visitante.setPartidosEmpatados(
                                    visitante.getPartidosEmpatados() + 1
                            );

                            local.setPuntos(local.getPuntos() + 1);
                            visitante.setPuntos(visitante.getPuntos() + 1);
                        }
                    }
                }
            }

            // Calcular diferencia de goles.
            List<Posicion> lista = new ArrayList<>(posiciones.values());

            for (Posicion posicion : lista) {

                posicion.setDiferenciaGoles(
                        posicion.getGolesFavor() -
                                posicion.getGolesContra()
                );
            }

            // Ordenar por puntos y después por diferencia de goles.
            lista.sort(
                    Comparator.comparingInt(Posicion::getPuntos)
                            .reversed()
                            .thenComparing(
                                    Comparator.comparingInt(
                                            Posicion::getDiferenciaGoles
                                    ).reversed()
                            )
                            .thenComparing(
                                    Comparator.comparingInt(
                                            Posicion::getGolesFavor
                                    ).reversed()
                            )
                            .thenComparing(Posicion::getNombreEquipo)
            );

            return lista;

        } catch (SQLException e) {

            System.out.println(
                    "Error al consultar posiciones: " + e.getMessage()
            );

            return new ArrayList<>();
        }
    }
}