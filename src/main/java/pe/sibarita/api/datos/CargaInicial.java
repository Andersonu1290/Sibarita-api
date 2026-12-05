package pe.sibarita.api.datos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Solo corre si sibarita.cargar-al-iniciar=true (variable CARGAR_AL_INICIAR). */
@Component
@ConditionalOnProperty(name = "sibarita.cargar-al-iniciar", havingValue = "true")
public class CargaInicial implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);
    private final CargadorDatos cargador;

    public CargaInicial(CargadorDatos cargador) {
        this.cargador = cargador;
    }

    @Override
    public void run(String... args) {
        log.info("Cargando datos de demo en MongoDB...");
        log.info("Datos cargados: {}", cargador.reiniciar());
    }
}
