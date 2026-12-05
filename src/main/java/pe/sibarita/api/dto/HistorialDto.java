package pe.sibarita.api.dto;

import java.time.Instant;

public record HistorialDto(String ticketId, Instant fecha, String autor, String accion) {}
