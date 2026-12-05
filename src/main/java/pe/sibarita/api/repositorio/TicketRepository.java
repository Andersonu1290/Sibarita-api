package pe.sibarita.api.repositorio;

import org.springframework.data.mongodb.repository.MongoRepository;
import pe.sibarita.api.modelo.Ticket;

public interface TicketRepository extends MongoRepository<Ticket, String> {}
