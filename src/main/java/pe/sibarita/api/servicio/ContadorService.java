package pe.sibarita.api.servicio;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import pe.sibarita.api.modelo.Contador;

@Service
public class ContadorService {
    private final MongoTemplate mongo;

    public ContadorService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    /** Incrementa de forma atómica ($inc) y devuelve el nuevo valor. */
    public long siguiente(String nombre) {
        Contador c = mongo.findAndModify(
                Query.query(Criteria.where("_id").is(nombre)),
                new Update().inc("valor", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Contador.class);
        return c.valor;
    }
}
