package pe.sibarita.api.servicio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import pe.sibarita.api.dto.NuevoProblemaRequest;
import pe.sibarita.api.dto.ProblemaDto;
import pe.sibarita.api.modelo.Problema;
import pe.sibarita.api.modelo.Ticket;
import pe.sibarita.api.repositorio.ProblemaRepository;

@Service
public class ProblemaService {
    private final MongoTemplate mongo;
    private final ProblemaRepository problemas;
    private final ContadorService contadores;

    public ProblemaService(MongoTemplate mongo, ProblemaRepository problemas, ContadorService contadores) {
        this.mongo = mongo;
        this.problemas = problemas;
        this.contadores = contadores;
    }

    /** Los ticketIds no se guardan en el problema: se calculan desde tickets.problemaId. */
    private Map<String, List<String>> ticketsPorProblema() {
        Query q = new Query(Criteria.where("problemaId").ne(null));
        q.fields().include("problemaId");
        Map<String, List<String>> mapa = new LinkedHashMap<>();
        for (Ticket t : mongo.find(q, Ticket.class)) {
            mapa.computeIfAbsent(t.problemaId, k -> new ArrayList<>()).add(t.id);
        }
        return mapa;
    }

    private static ProblemaDto aDto(Problema p, List<String> ticketIds) {
        return new ProblemaDto(p.id, p.titulo, p.causaRaiz, p.estado, ticketIds);
    }

    public List<ProblemaDto> listar() {
        Map<String, List<String>> porProblema = ticketsPorProblema();
        return problemas.findAll().stream()
                .map(p -> aDto(p, porProblema.getOrDefault(p.id, List.of())))
                .toList();
    }

    public ProblemaDto abrir(NuevoProblemaRequest r) {
        Problema p = new Problema();
        p.id = String.format("PR-%02d", contadores.siguiente("problema"));
        p.titulo = r.titulo();
        p.causaRaiz = "Por determinar";
        p.estado = "En análisis";
        problemas.save(p);

        List<String> ids = r.ticketIds() == null ? List.of() : r.ticketIds();
        if (!ids.isEmpty()) {
            mongo.updateMulti(Query.query(Criteria.where("id").in(ids)),
                    new Update().set("problemaId", p.id), Ticket.class);
        }
        return aDto(p, ticketsPorProblema().getOrDefault(p.id, List.of()));
    }
}
