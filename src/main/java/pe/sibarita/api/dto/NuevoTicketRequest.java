package pe.sibarita.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record NuevoTicketRequest(
        @NotBlank String reportante,
        @NotBlank @Pattern(regexp = "Planta|Almacén|Facturación|Oficinas") String area,
        @NotBlank String servicioId,
        @NotBlank @Pattern(regexp = "Portal|Teléfono|Correo|Presencial") String canal,
        @NotBlank String descripcion,
        @NotBlank @Pattern(regexp = "Bajo|Medio|Alto") String impacto,
        @NotBlank @Pattern(regexp = "Bajo|Medio|Alto") String urgencia) {}
