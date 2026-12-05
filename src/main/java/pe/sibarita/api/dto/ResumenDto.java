package pe.sibarita.api.dto;

import java.util.Map;

public record ResumenDto(int total, Map<String, Integer> porEstado, long tiempoPromedioMin, int resueltos,
                         int dentroSla, double cumplimientoSla, int metaSla, double disponibilidadErp,
                         double metaDisponibilidad) {}
