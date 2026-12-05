package pe.sibarita.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record NuevoProblemaRequest(@NotBlank String titulo, List<String> ticketIds) {}
