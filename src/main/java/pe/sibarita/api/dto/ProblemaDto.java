package pe.sibarita.api.dto;

import java.util.List;

public record ProblemaDto(String id, String titulo, String causaRaiz, String estado, List<String> ticketIds) {}
