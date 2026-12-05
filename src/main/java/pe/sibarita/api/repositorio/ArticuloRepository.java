package pe.sibarita.api.repositorio;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import pe.sibarita.api.modelo.Articulo;

public interface ArticuloRepository extends MongoRepository<Articulo, String> {
    List<Articulo> findByServicioId(String servicioId);
}
