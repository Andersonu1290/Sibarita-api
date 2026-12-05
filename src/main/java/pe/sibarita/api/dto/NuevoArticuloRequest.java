package pe.sibarita.api.dto;

import jakarta.validation.constraints.NotBlank;

public record NuevoArticuloRequest(@NotBlank String titulo, @NotBlank String servicioId,
                                   @NotBlank String sintoma, @NotBlank String solucion, String ticketOrigen) {}
