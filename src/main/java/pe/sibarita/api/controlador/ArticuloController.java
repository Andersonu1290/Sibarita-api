package pe.sibarita.api.controlador;

import jakarta.validation.Valid;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.sibarita.api.dto.NuevoArticuloRequest;
import pe.sibarita.api.modelo.Articulo;
import pe.sibarita.api.repositorio.ArticuloRepository;
import pe.sibarita.api.servicio.ContadorService;

@RestController
@RequestMapping("/api/articulos")
public class ArticuloController {
    private final ArticuloRepository articulos;
    private final ContadorService contadores;

    public ArticuloController(ArticuloRepository articulos, ContadorService contadores) {
        this.articulos = articulos;
        this.contadores = contadores;
    }

    @GetMapping
    public List<Articulo> buscar(@RequestParam(name = "servicioId", required = false) String servicioId) {
        return servicioId == null || servicioId.isBlank() ? articulos.findAll() : articulos.findByServicioId(servicioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Articulo crear(@Valid @RequestBody NuevoArticuloRequest n) {
        Articulo a = new Articulo();
        a.id = String.format("KB-%03d", contadores.siguiente("articulo"));
        a.titulo = n.titulo();
        a.servicioId = n.servicioId();
        a.sintoma = n.sintoma();
        a.solucion = n.solucion();
        a.ticketOrigen = n.ticketOrigen();
        a.creado = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        return articulos.save(a);
    }
}
