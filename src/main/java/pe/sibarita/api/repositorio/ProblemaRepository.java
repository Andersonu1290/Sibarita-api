package pe.sibarita.api.repositorio;

import org.springframework.data.mongodb.repository.MongoRepository;
import pe.sibarita.api.modelo.Problema;

public interface ProblemaRepository extends MongoRepository<Problema, String> {}
