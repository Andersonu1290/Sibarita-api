package pe.sibarita.api.dto;

import jakarta.validation.constraints.NotBlank;

public record NotaRequest(String autor, @NotBlank String nota) {}
