package pe.sibarita.api.controlador;

import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.sibarita.api.datos.CargadorDatos;

/**
 * Solo para la demo: borra y recarga los datos con fechas frescas.
 * Activo por defecto (desarrollo). En producción se apaga con sibarita.admin-habilitado=false,
 * porque cualquiera que conozca la URL podría borrar todos los datos.
 */
@RestController
@RequestMapping("/admin")
@ConditionalOnProperty(name = "sibarita.admin-habilitado", havingValue = "true", matchIfMissing = true)
public class AdminController {
    private final CargadorDatos cargador;

    public AdminController(CargadorDatos cargador) {
        this.cargador = cargador;
    }

    @PostMapping("/reiniciar-demo")
    public Map<String, Integer> reiniciarDemo() {
        return cargador.reiniciar();
    }
}
