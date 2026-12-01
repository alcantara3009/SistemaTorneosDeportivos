package com.torneos.strategy;

import com.torneos.dao.JornadaDAO;
import com.torneos.dao.PartidoDAO;
import com.torneos.dao.TorneoDAO;
import com.torneos.model.Equipo;
import com.torneos.model.Torneo;
import com.torneos.dao.ResultadoDAO;
import com.torneos.model.Partido;
import com.torneos.model.Resultado;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class EliminacionDirectaStrategy implements EstrategiaCalendario {

    private JornadaDAO jornadaDAO;
    private PartidoDAO partidoDAO;
    private TorneoDAO torneoDAO;

    public EliminacionDirectaStrategy() {
        this.jornadaDAO = new JornadaDAO();
        this.partidoDAO = new PartidoDAO();
        this.torneoDAO = new TorneoDAO();
    }


    private Integer obtenerGanador(Partido partido) {

        ResultadoDAO resultadoDAO = new ResultadoDAO();

        Resultado resultado = resultadoDAO.consultarResultadoPorPartido(
                partido.getIdPartido()
        );

        if (resultado == null) {
            return null;
        }

        if (resultado.getGolesLocal() > resultado.getGolesVisitante()) {
            return partido.getIdEquipoLocal();
        }

        if (resultado.getGolesVisitante() > resultado.getGolesLocal()) {
            return partido.getIdEquipoVisitante();
        }

        // En eliminación directa no puede haber empates.
        return null;
    }


    @Override
    public void generarCalendario(int idTorneo, List<Equipo> equipos) {

        // Validar los equipos participantes
        if (equipos == null || equipos.size() < 2) {
            System.out.println(
                    "Se necesitan al menos 2 equipos para generar el calendario."
            );
            return;
        }

        List<Equipo> participantes = new ArrayList<>(equipos);

        int cantidadEquipos = participantes.size();

        // Calcular la potencia de dos necesaria
        int potenciaDos = 1;
        int cantidadRondas = 0;

        while (potenciaDos < cantidadEquipos) {
            potenciaDos *= 2;
            cantidadRondas++;
        }

        // Calcular los descansos y partidos iniciales
        int cantidadDescansos = potenciaDos - cantidadEquipos;

        int partidosPrimeraRonda =
                cantidadEquipos - potenciaDos / 2;

        System.out.println("Equipos participantes: " + cantidadEquipos);
        System.out.println("Cantidad de rondas: " + cantidadRondas);
        System.out.println("Equipos que descansan: " + cantidadDescansos);
        System.out.println("Partidos de la primera ronda: " + partidosPrimeraRonda);

        // Consultar información del torneo
        Torneo torneo = torneoDAO.consultarTorneoPorId(idTorneo);

        if (torneo == null) {
            System.out.println("No se encontró el torneo.");
            return;
        }

        LocalDate fechaInicio = torneo.getFechaInicio();
        LocalDate fechaFin = torneo.getFechaFin();

        // Validar que todas las rondas quepan en las fechas
        for (int i = 0; i < cantidadRondas; i++) {

            LocalDate fechaRonda = fechaInicio.plusWeeks(i);

            if (fechaRonda.isAfter(fechaFin)) {
                System.out.println(
                        "No hay suficientes fechas para completar el torneo."
                );
                return;
            }
        }

        // Registrar la primera jornada
        int idJornada = jornadaDAO.registrarJornada(
                idTorneo,
                1,
                fechaInicio
        );

        if (idJornada == -1) {
            System.out.println("Error al registrar la primera ronda.");
            return;
        }

        // Los primeros equipos reciben descanso.
        // Los demás participan en los partidos iniciales.
        for (int i = 0; i < partidosPrimeraRonda; i++) {

            int indiceLocal = cantidadDescansos + (i * 2);
            int indiceVisitante = indiceLocal + 1;

            Equipo local = participantes.get(indiceLocal);
            Equipo visitante = participantes.get(indiceVisitante);

            boolean registrado = partidoDAO.registrarPartido(
                    idJornada,
                    local.getIdEquipo(),
                    visitante.getIdEquipo(),
                    fechaInicio,
                    LocalTime.of(18, 0),
                    "Programado"
            );

            if (!registrado) {
                System.out.println("Error al registrar un partido.");
                return;
            }

            System.out.println(
                    "Partido registrado: " +
                            local.getNombre() + " vs " +
                            visitante.getNombre()
            );
        }

        System.out.println("Primera ronda generada correctamente.");
    }


    public void avanzarRonda(int idTorneo) {

        List<Integer> jornadas =
                jornadaDAO.consultarJornadasPorTorneo(idTorneo);

        if (jornadas.isEmpty()) {
            return;
        }

        int idUltimaJornada = jornadas.get(jornadas.size() - 1);

        List<com.torneos.model.Partido> partidos =
                partidoDAO.consultarPartidosPorJornada(idUltimaJornada);

        if (partidos.isEmpty()) {
            return;
        }

        // Obtener los ganadores de la ronda actual.
        List<Integer> ganadores = new ArrayList<>();

        for (Partido partido : partidos) {

            Integer ganador = obtenerGanador(partido);

            // Si falta algún resultado, todavía no se genera otra ronda.
            if (ganador == null) {
                return;
            }

            ganadores.add(ganador);
        }

        // Obtener los equipos inscritos en el torneo.
        List<Equipo> equipos =
                torneoDAO.consultarEquiposPorTorneo(idTorneo);

        List<Integer> siguientesParticipantes = new ArrayList<>();

        // En la primera ronda también se incorporan los equipos
        // que obtuvieron descanso.
        if (jornadas.size() == 1) {

            int idPrimeraJornada = jornadas.get(0);

            List<Partido> primerosPartidos =
                    partidoDAO.consultarPartidosPorJornada(idPrimeraJornada);

            Set<Integer> equiposQueJugaron = new HashSet<>();

            for (Partido partido : primerosPartidos) {
                equiposQueJugaron.add(partido.getIdEquipoLocal());
                equiposQueJugaron.add(partido.getIdEquipoVisitante());
            }

            for (Equipo equipo : equipos) {
                if (!equiposQueJugaron.contains(equipo.getIdEquipo())) {
                    siguientesParticipantes.add(equipo.getIdEquipo());
                }
            }
        }

        siguientesParticipantes.addAll(ganadores);

        // Si queda un solo equipo, el torneo terminó.
        if (siguientesParticipantes.size() <= 1) {
            System.out.println("El torneo de eliminación directa ha finalizado.");
            return;
        }

        // Debe existir un número par de participantes.
        if (siguientesParticipantes.size() % 2 != 0) {
            System.out.println("Error: cantidad impar de participantes.");
            return;
        }

        Torneo torneo = torneoDAO.consultarTorneoPorId(idTorneo);

        if (torneo == null) {
            return;
        }

        int numeroNuevaJornada = jornadas.size() + 1;

        LocalDate fechaNuevaJornada =
                torneo.getFechaInicio().plusWeeks(jornadas.size());

        if (fechaNuevaJornada.isAfter(torneo.getFechaFin())) {
            System.out.println("No hay fechas disponibles para la siguiente ronda.");
            return;
        }

        int idNuevaJornada = jornadaDAO.registrarJornada(
                idTorneo,
                numeroNuevaJornada,
                fechaNuevaJornada
        );

        if (idNuevaJornada <= 0) {
            return;
        }

        // Crear los enfrentamientos de la siguiente ronda.
        for (int i = 0; i < siguientesParticipantes.size(); i += 2) {

            int idEquipoLocal = siguientesParticipantes.get(i);
            int idEquipoVisitante = siguientesParticipantes.get(i + 1);

            partidoDAO.registrarPartido(
                    idNuevaJornada,
                    idEquipoLocal,
                    idEquipoVisitante,
                    fechaNuevaJornada,
                    LocalTime.of(18, 0),
                    "Programado"
            );
        }

        System.out.println("Se generó la jornada " + numeroNuevaJornada);
    }

}
