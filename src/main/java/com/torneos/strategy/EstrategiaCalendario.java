package com.torneos.strategy;

import com.torneos.model.Equipo;
import java.util.List;

public interface EstrategiaCalendario {

    void generarCalendario(
            int idTorneo,
            List<Equipo> equipos
    );
}