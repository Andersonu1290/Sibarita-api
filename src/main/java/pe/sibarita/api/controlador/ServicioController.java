package pe.sibarita.api.controlador;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.sibarita.api.modelo.Servicio;
import pe.sibarita.api.repositorio.ServicioRepository;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {
    private final ServicioRepository servicios;

    public ServicioController(ServicioRepository servicios) {
        this.servicios = servicios;
    }

    @GetMapping
    public List<Servicio> listar() {
        return servicios.findAll();
    }
}
