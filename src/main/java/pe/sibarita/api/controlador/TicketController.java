package pe.sibarita.api.controlador;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.sibarita.api.dto.*;
import pe.sibarita.api.modelo.Ticket;
import pe.sibarita.api.servicio.TicketService;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService tickets;

    public TicketController(TicketService tickets) {
        this.tickets = tickets;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket crear(@Valid @RequestBody NuevoTicketRequest n) {
        return tickets.crear(n);
    }

    @GetMapping
    public List<Ticket> listar(@RequestParam(name = "estado", required = false) String estado,
                               @RequestParam(name = "prioridad", required = false) String prioridad,
                               @RequestParam(name = "responsable", required = false) String responsable,
                               @RequestParam(name = "texto", required = false) String texto) {
        return tickets.listar(estado, prioridad, responsable, texto);
    }

    @GetMapping("/{id}")
    public TicketDetalleDto obtener(@PathVariable("id") String id) {
        return tickets.detalle(id);
    }

    @PatchMapping("/{id}/estado")
    public Ticket cambiarEstado(@PathVariable("id") String id, @Valid @RequestBody EstadoRequest r) {
        return tickets.cambiarEstado(id, r);
    }

    @PatchMapping("/{id}/escalar")
    public Ticket escalar(@PathVariable("id") String id, @RequestBody EscalarRequest r) {
        return tickets.escalar(id, r);
    }

    @PostMapping("/{id}/notas")
    public Ticket agregarNota(@PathVariable("id") String id, @Valid @RequestBody NotaRequest r) {
        return tickets.agregarNota(id, r);
    }

    @PatchMapping("/{id}/resolver")
    public Ticket resolver(@PathVariable("id") String id, @Valid @RequestBody ResolverRequest r) {
        return tickets.resolver(id, r);
    }
}
