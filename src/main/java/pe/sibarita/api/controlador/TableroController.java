package pe.sibarita.api.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.sibarita.api.dto.ResumenDto;
import pe.sibarita.api.servicio.ResumenService;

@RestController
@RequestMapping("/api/tableros")
public class TableroController {
    private final ResumenService resumen;

    public TableroController(ResumenService resumen) {
        this.resumen = resumen;
    }

    @GetMapping("/resumen")
    public ResumenDto resumen() {
        return resumen.obtener();
    }
}
