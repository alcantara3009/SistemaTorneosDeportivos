package com.torneos.strategy;

import com.torneos.model.Equipo;
import com.torneos.dao.JornadaDAO;
import com.torneos.dao.PartidoDAO;
import com.torneos.dao.TorneoDAO;
import com.torneos.model.Torneo;

import java.util.List;
import java.util.ArrayList;

public class LigaStrategy implements EstrategiaCalendario {

    private JornadaDAO jornadaDAO;
    private PartidoDAO partidoDAO;
    private TorneoDAO torneoDAO;

    public LigaStrategy() {
        this.jornadaDAO = new JornadaDAO();
        this.partidoDAO = new PartidoDAO();
        this.torneoDAO = new TorneoDAO();
    }

    @Override
    public void generarCalendario(int idTorneo, List<Equipo> equipos) {

        if (equipos == null || equipos.size() < 2) {
            System.out.println("Se necesitan al menos 2 equipos para generar el calendario.");
            return;
        }

        List<Equipo> participantes = new java.util.ArrayList<>(equipos);

        // Si la cantidad de equipos es impar, agregamos un espacio libre.
        if (participantes.size() % 2 != 0) {
            participantes.add(null);
        }

        int cantidadEquipos = participantes.size();
        int cantidadJornadas = cantidadEquipos - 1;
        int partidosPorJornada = cantidadEquipos / 2;

        Torneo torneo = torneoDAO.consultarTorneoPorId(idTorneo);

        if (torneo == null) {
            System.out.println("No se encontró el torneo.");
            return;
        }

        java.time.LocalDate fechaInicio = torneo.getFechaInicio();
        java.time.LocalDate fechaFin = torneo.getFechaFin();

        for (int i = 0; i < cantidadJornadas; i++) {

            java.time.LocalDate fechaJornada = fechaInicio.plusWeeks(i);

            if (fechaJornada.isAfter(fechaFin)) {
                System.out.println("No hay suficientes fechas para generar todas las jornadas.");
                return;
            }
        }

        List<Equipo> rotacion = new ArrayList<>(participantes);

        for (int numeroJornada = 1;
             numeroJornada <= cantidadJornadas;
             numeroJornada++) {

            java.time.LocalDate fechaJornada =
                    fechaInicio.plusWeeks(numeroJornada - 1);

            int idJornada = jornadaDAO.registrarJornada(
                    idTorneo,
                    numeroJornada,
                    fechaJornada
            );

            if (idJornada == -1) {
                System.out.println("Error al registrar la jornada.");
                return;
            }

            for (int i = 0; i < partidosPorJornada; i++) {

                Equipo local = rotacion.get(i);
                Equipo visitante = rotacion.get(cantidadEquipos - 1 - i);

                if (local != null && visitante != null) {

                    boolean registrado = partidoDAO.registrarPartido(
                            idJornada,
                            local.getIdEquipo(),
                            visitante.getIdEquipo(),
                            fechaJornada,
                            java.time.LocalTime.of(18, 0),
                            "Programado"
                    );

                    if (!registrado) {
                        System.out.println("Error al registrar un partido.");
                        return;
                    }
                }
            }

            // Rotar los equipos para preparar la siguiente jornada
            Equipo ultimo = rotacion.remove(cantidadEquipos - 1);
            rotacion.add(1, ultimo);
        }
    }
}