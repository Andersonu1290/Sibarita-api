package pe.sibarita.api.servicio;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.sibarita.api.dto.*;
import pe.sibarita.api.modelo.*;
import pe.sibarita.api.reglas.ReglasSla;
import pe.sibarita.api.repositorio.ServicioRepository;
import pe.sibarita.api.repositorio.TicketRepository;

@Service
public class TicketService {
    private static final Set<String> ESTADOS = Set.of("Nuevo", "En atención", "Escalado", "Resuelto", "Cerrado");

    private final MongoTemplate mongo;
    private final TicketRepository tickets;
    private final ServicioRepository servicios;
    private final ContadorService contadores;

    public TicketService(MongoTemplate mongo, TicketRepository tickets, ServicioRepository servicios,
                         ContadorService contadores) {
        this.mongo = mongo;
        this.tickets = tickets;
        this.servicios = servicios;
        this.contadores = contadores;
    }

    private static Instant ahora() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }

    private static boolean hay(String s) {
        return s != null && !s.isBlank();
    }

    private static String autorDe(String autor) {
        return hay(autor) ? autor : "Sistema";
    }

    private static void anotar(Ticket t, String autor, String accion) {
        t.historial.add(new EntradaHistorial(ahora(), autorDe(autor), accion));
    }

    public Ticket obtener(String id) {
        return tickets.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el ticket " + id));
    }

    // ---------- crear ----------
    public Ticket crear(NuevoTicketRequest n) {
        Servicio s = servicios.findById(n.servicioId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Servicio inexistente: " + n.servicioId()));
        Instant creado = ahora();

        Ticket t = new Ticket();
        t.id = "TK-" + contadores.siguiente("ticket");
        t.creado = creado;
        t.reportante = n.reportante();
        t.area = n.area();
        t.servicioId = n.servicioId();
        t.canal = n.canal();
        t.descripcion = n.descripcion();
        t.impacto = n.impacto();
        t.urgencia = n.urgencia();
        t.prioridad = ReglasSla.calcularPrioridad(s, n.impacto(), n.urgencia());
        t.estado = "Nuevo";
        t.nivel = "N1";
        t.responsable = "Service Desk";
        t.slaMin = ReglasSla.calcularSlaMin(s, t.prioridad);
        t.venceSla = ReglasSla.venceEn(creado, t.slaMin);
        t.historial.add(new EntradaHistorial(creado, n.reportante(),
                "Ticket registrado por " + n.canal().toLowerCase(Locale.ROOT)));
        return tickets.save(t);
    }

    // ---------- listar con filtros ----------
    public List<Ticket> listar(String estado, String prioridad, String responsable, String texto) {
        Query q = new Query();
        if (hay(estado)) q.addCriteria(Criteria.where("estado").is(estado));
        if (hay(prioridad)) q.addCriteria(Criteria.where("prioridad").is(prioridad));
        if (hay(responsable)) q.addCriteria(Criteria.where("responsable").is(responsable));
        if (hay(texto)) {
            String rx = Pattern.quote(texto.trim());
            q.addCriteria(new Criteria().orOperator(
                    Criteria.where("id").regex(rx, "i"),
                    Criteria.where("descripcion").regex(rx, "i")));
        }
        q.with(Sort.by(Sort.Direction.DESC, "creado"));
        q.fields().exclude("historial");
        return mongo.find(q, Ticket.class);
    }

    // ---------- detalle ----------
    public TicketDetalleDto detalle(String id) {
        Ticket t = obtener(id);
        Servicio s = servicios.findById(t.servicioId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "El ticket " + id + " apunta a un servicio inexistente: " + t.servicioId));
        List<HistorialDto> h = t.historial.stream()
                .sorted(Comparator.comparing((EntradaHistorial e) -> e.fecha))
                .map(e -> new HistorialDto(t.id, e.fecha, e.autor, e.accion))
                .toList();
        return new TicketDetalleDto(t, h, s);
    }

    // ---------- acciones ----------
    public Ticket cambiarEstado(String id, EstadoRequest r) {
        if (!ESTADOS.contains(r.estado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido: " + r.estado());
        }
        Ticket t = obtener(id);
        boolean estabaCerrado = "Resuelto".equals(t.estado) || "Cerrado".equals(t.estado);
        boolean quedaCerrado = "Resuelto".equals(r.estado()) || "Cerrado".equals(r.estado());
        if (estabaCerrado && !quedaCerrado) { // reapertura: el SLA vuelve a correr
            t.resueltoEn = null;
            t.cerradoEn = null;
        }
        t.estado = r.estado();
        if ("Cerrado".equals(r.estado())) t.cerradoEn = ahora();
        anotar(t, r.autor(), "Estado: " + r.estado() + (hay(r.nota()) ? " — " + r.nota() : ""));
        return tickets.save(t);
    }

    public Ticket escalar(String id, EscalarRequest r) {
        Ticket t = obtener(id);
        t.nivel = "N2";
        t.estado = "Escalado";
        t.responsable = "Soporte Técnico";
        anotar(t, r.autor(), "Escalado a Soporte Técnico (N2)" + (hay(r.nota()) ? " — " + r.nota() : ""));
        return tickets.save(t);
    }

    public Ticket agregarNota(String id, NotaRequest r) {
        Ticket t = obtener(id);
        anotar(t, r.autor(), "Nota: " + r.nota());
        return tickets.save(t);
    }

    public Ticket resolver(String id, ResolverRequest r) {
        Ticket t = obtener(id);
        Instant ahora = ahora();
        t.solucion = r.solucion();
        t.resueltoEn = ahora;
        t.estado = r.conformeUsuario() ? "Cerrado" : "Resuelto";
        t.cerradoEn = r.conformeUsuario() ? ahora : null;
        anotar(t, r.autor(), "Resuelto: " + r.solucion());
        if (r.conformeUsuario()) anotar(t, t.reportante, "Cerrado con conformidad del usuario");
        return tickets.save(t);
    }
}
