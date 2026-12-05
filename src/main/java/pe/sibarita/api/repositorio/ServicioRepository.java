package pe.sibarita.api.repositorio;

import org.springframework.data.mongodb.repository.MongoRepository;
import pe.sibarita.api.modelo.Servicio;

public interface ServicioRepository extends MongoRepository<Servicio, String> {}
