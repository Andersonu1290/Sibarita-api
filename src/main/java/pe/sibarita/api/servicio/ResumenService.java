package pe.sibarita.api.servicio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import pe.sibarita.api.dto.ResumenDto;
import pe.sibarita.api.modelo.Ticket;

/** Resumen del tablero calculado con UNA agregación de MongoDB ($group). */
@Service
public class ResumenService {
    private static final List<String> ESTADOS = List.of("Nuevo", "En atención", "Escalado", "Resuelto", "Cerrado");

    private final MongoTemplate mongo;

    @Value("${sibarita.meta-sla:95}") private int metaSla;
    @Value("${sibarita.disponibilidad-erp:99.42}") private double disponibilidadErp; // valor ilustrativo (Figura 6)
    @Value("${sibarita.meta-disponibilidad:99.2}") private double metaDisponibilidad;

    public ResumenService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    private static Document suma(Object expresion) {
        return new Document("$sum", expresion);
    }

    private static Document cond(Object si, Object entonces, Object sino) {
        return new Document("$cond", List.of(si, entonces, sino));
    }

    private static int entero(Document d, String clave) {
        Object o = d == null ? null : d.get(clave);
        return o instanceof Number n ? n.intValue() : 0;
    }

    public ResumenDto obtener() {
        // "tiene resueltoEn": $ifNull devuelve la fecha (verdadera) o false si no existe.
        Document resuelto = new Document("$ifNull", List.of("$resueltoEn", false));
        Document group = new Document("_id", null).append("total", suma(1));
        for (int i = 0; i < ESTADOS.size(); i++) {
            group.append("e" + i, suma(cond(new Document("$eq", List.of("$estado", ESTADOS.get(i))), 1, 0)));
        }
        group.append("resueltos", suma(cond(resuelto, 1, 0)));
        group.append("dentroSla", suma(cond(new Document("$and", List.of(resuelto,
                new Document("$lte", List.of("$resueltoEn", "$venceSla")))), 1, 0)));
        group.append("minutos", suma(cond(resuelto, new Document("$divide", List.of(
                new Document("$subtract", List.of("$resueltoEn", "$creado")), 60000)), 0)));

        List<Document> pipeline = new ArrayList<>();
        pipeline.add(new Document("$group", group));
        Document r = mongo.getCollection(mongo.getCollectionName(Ticket.class)).aggregate(pipeline).first();

        Map<String, Integer> porEstado = new LinkedHashMap<>();
        for (int i = 0; i < ESTADOS.size(); i++) porEstado.put(ESTADOS.get(i), entero(r, "e" + i));

        int total = entero(r, "total");
        int resueltos = entero(r, "resueltos");
        int dentro = entero(r, "dentroSla");
        double minutos = r != null && r.get("minutos") instanceof Number n ? n.doubleValue() : 0;
        long promedio = resueltos > 0 ? Math.round(minutos / resueltos) : 0;
        double cumplimiento = resueltos > 0 ? Math.round((double) dentro / resueltos * 1000) / 10.0 : 0;

        return new ResumenDto(total, porEstado, promedio, resueltos, dentro, cumplimiento, metaSla,
                disponibilidadErp, metaDisponibilidad);
    }
}
