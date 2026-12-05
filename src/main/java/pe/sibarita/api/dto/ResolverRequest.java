package pe.sibarita.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ResolverRequest(@NotBlank String solucion, boolean conformeUsuario, String autor) {}
