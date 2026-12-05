package pe.sibarita.api.dto;

import java.util.List;
import pe.sibarita.api.modelo.Servicio;
import pe.sibarita.api.modelo.Ticket;

public record TicketDetalleDto(Ticket ticket, List<HistorialDto> historial, Servicio servicio) {}
