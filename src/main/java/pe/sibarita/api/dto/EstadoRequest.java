package pe.sibarita.api.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoRequest(@NotBlank String estado, String autor, String nota) {}
