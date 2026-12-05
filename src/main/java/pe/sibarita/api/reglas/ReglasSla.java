package pe.sibarita.api.reglas;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import pe.sibarita.api.modelo.Servicio;

/** Réplica en backend de sla.ts del front. La API es la fuente de verdad. */
public final class ReglasSla {
    private static final Map<String, Integer> VALOR = Map.of("Bajo", 1, "Medio", 2, "Alto", 3);

    private ReglasSla() {}

    /** Matriz impacto × urgencia. Servicio crítico (P1) con impacto Alto fuerza P1. */
    public static String calcularPrioridad(Servicio s, String impacto, String urgencia) {
        if ("P1".equals(s.criticidad) && "Alto".equals(impacto)) return "P1";
        int p = VALOR.get(impacto) * VALOR.get(urgencia);
        return p >= 9 ? "P1" : p >= 4 ? "P2" : "P3";
    }

    /** P1 = 15 min. En P2/P3 manda el SLA del servicio; si es de 15 min, respaldo por prioridad. */
    public static int calcularSlaMin(Servicio s, String prioridad) {
        if ("P1".equals(prioridad)) return 15;
        if (s.slaMin > 15) return s.slaMin;
        return "P2".equals(prioridad) ? 60 : 240;
    }

    public static Instant venceEn(Instant creado, int slaMin) {
        return creado.plus(slaMin, ChronoUnit.MINUTES);
    }
}
