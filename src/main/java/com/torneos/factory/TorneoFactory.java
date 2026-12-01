package com.torneos.factory;

import com.torneos.strategy.EstrategiaCalendario;
import com.torneos.strategy.LigaStrategy;
import com.torneos.strategy.EliminacionDirectaStrategy;

public class TorneoFactory {

    public static EstrategiaCalendario crearEstrategia(String formato) {

        if (formato == null) {
            return null;
        }

        if (formato.equalsIgnoreCase("Liga")) {
            return new LigaStrategy();
        }

        if (formato.equalsIgnoreCase("Eliminación directa")) {
            return new EliminacionDirectaStrategy();
        }

        return null;
    }
}
