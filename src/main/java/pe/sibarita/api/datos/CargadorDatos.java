package pe.sibarita.api.datos;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.TextIndexDefinition;
import org.springframework.stereotype.Component;
import pe.sibarita.api.modelo.*;
import pe.sibarita.api.reglas.ReglasSla;

/**
 * Borra y vuelve a cargar los datos de demo desde src/main/resources/datos/*.json.
 * Los JSON guardan tiempos relativos (minutosAtras, duracionMin); aquí se convierten
 * en fechas reales, así los relojes de SLA arrancan coherentes en cada demo.
 */
@Component
public class CargadorDatos {

    /** Fila de tickets.json. Prioridad, SLA, vencimiento e historial se derivan con las reglas. */
    record SemillaTicket(String id, long minutosAtras, String reportante, String area, String servicioId,
                         String canal, String descripcion, String impacto, String urgencia, String estado,
                         String nivel, String responsable, Long duracionMin, String problemaId, String solucion) {}

    private final MongoTemplate mongo;
    private final ObjectMapper mapper;

    public CargadorDatos(MongoTemplate mongo, ObjectMapper mapper) {
        this.mongo = mongo;
        this.mapper = mapper;
    }

    public Map<String, Integer> reiniciar() {
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.MILLIS); // Mongo guarda milisegundos

        List<Servicio> servicios = leer("servicios.json", Servicio.class);
        List<Problema> problemas = leer("problemas.json", Problema.class);
        List<Articulo> articulos = leer("articulos.json", Articulo.class);
        List<SemillaTicket> semillas = leer("tickets.json", SemillaTicket.class);
        articulos.forEach(a -> a.creado = ahora);

        Map<String, Servicio> porId = new LinkedHashMap<>();
        servicios.forEach(s -> porId.put(s.id, s));
        List<Ticket> tickets = new ArrayList<>();
        for (SemillaTicket s : semillas) tickets.add(construirTicket(s, porId, ahora));

        // Si algo falla al leer, no se ha borrado nada todavía.
        for (Class<?> c : List.of(Servicio.class, Ticket.class, Problema.class, Articulo.class, Contador.class)) {
            mongo.dropCollection(c);
        }
        mongo.insert(servicios, Servicio.class);
        mongo.insert(tickets, Ticket.class);
        mongo.insert(problemas, Problema.class);
        mongo.insert(articulos, Articulo.class);

        // Último número usado: el siguiente será TK-1045, PR-10 y KB-006.
        mongo.insert(List.of(new Contador("ticket", 1044), new Contador("problema", 9),
                new Contador("articulo", 5)), Contador.class);

        crearIndices();

        Map<String, Integer> resumen = new LinkedHashMap<>();
        resumen.put("servicios", servicios.size());
        resumen.put("tickets", tickets.size());
        resumen.put("problemas", problemas.size());
        resumen.put("articulos", articulos.size());
        resumen.put("contadores", 3);
        return resumen;
    }

    private Ticket construirTicket(SemillaTicket s, Map<String, Servicio> servicios, Instant ahora) {
        Servicio srv = servicios.get(s.servicioId());
        if (srv == null) throw new IllegalStateException("Servicio inexistente en " + s.id() + ": " + s.servicioId());

        Instant creado = ahora.minus(s.minutosAtras(), ChronoUnit.MINUTES);
        Instant resuelto = s.duracionMin() != null ? creado.plus(s.duracionMin(), ChronoUnit.MINUTES) : null;
        boolean cerrado = "Cerrado".equals(s.estado());

        Ticket t = new Ticket();
        t.id = s.id();
        t.creado = creado;
        t.reportante = s.reportante();
        t.area = s.area();
        t.servicioId = s.servicioId();
        t.canal = s.canal();
        t.descripcion = s.descripcion();
        t.impacto = s.impacto();
        t.urgencia = s.urgencia();
        t.prioridad = ReglasSla.calcularPrioridad(srv, s.impacto(), s.urgencia());
        t.estado = s.estado();
        t.nivel = s.nivel();
        t.responsable = s.responsable();
        t.slaMin = ReglasSla.calcularSlaMin(srv, t.prioridad);
        t.venceSla = ReglasSla.venceEn(creado, t.slaMin);
        t.solucion = s.solucion();
        t.problemaId = s.problemaId();
        t.resueltoEn = resuelto;
        t.cerradoEn = cerrado && resuelto != null ? resuelto.plus(5, ChronoUnit.MINUTES) : null;

        t.historial.add(new EntradaHistorial(creado, s.reportante(),
                "Ticket registrado por " + s.canal().toLowerCase(Locale.ROOT)));
        if ("N2".equals(s.nivel())) {
            t.historial.add(new EntradaHistorial(creado.plus(5, ChronoUnit.MINUTES), "Service Desk",
                    "Escalado a Soporte Técnico (N2)"));
        }
        if (resuelto != null) {
            t.historial.add(new EntradaHistorial(resuelto, s.responsable(), "Resuelto: " + s.solucion()));
            if (cerrado) {
                t.historial.add(new EntradaHistorial(t.cerradoEn, s.reportante(),
                        "Cerrado con conformidad del usuario"));
            }
        }
        return t;
    }

    private void crearIndices() {
        var ops = mongo.indexOps(Ticket.class);
        ops.ensureIndex(new Index().on("estado", Sort.Direction.ASC));
        ops.ensureIndex(new Index().on("prioridad", Sort.Direction.ASC));
        ops.ensureIndex(new Index().on("servicioId", Sort.Direction.ASC));
        ops.ensureIndex(new Index().on("problemaId", Sort.Direction.ASC));
        ops.ensureIndex(new Index().on("creado", Sort.Direction.DESC));
        ops.ensureIndex(new TextIndexDefinition.TextIndexDefinitionBuilder()
                .onField("descripcion").withDefaultLanguage("spanish").build());
    }

    private <T> List<T> leer(String archivo, Class<T> tipo) {
        try (InputStream in = new ClassPathResource("datos/" + archivo).getInputStream()) {
            return mapper.readerForListOf(tipo).readValue(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer datos/" + archivo, e);
        }
    }
}
