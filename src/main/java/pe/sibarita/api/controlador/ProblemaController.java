package pe.sibarita.api.controlador;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.sibarita.api.dto.NuevoProblemaRequest;
import pe.sibarita.api.dto.ProblemaDto;
import pe.sibarita.api.servicio.ProblemaService;

@RestController
@RequestMapping("/api/problemas")
public class ProblemaController {
    private final ProblemaService problemas;

    public ProblemaController(ProblemaService problemas) {
        this.problemas = problemas;
    }

    @GetMapping
    public List<ProblemaDto> listar() {
        return problemas.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProblemaDto abrir(@Valid @RequestBody NuevoProblemaRequest r) {
        return problemas.abrir(r);
    }
}
