package pe.sibarita.api.modelo;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document("articulos")
public class Articulo {
    @Id public String id;
    public String titulo;
    public String servicioId;
    public String sintoma;
    public String solucion;
    public String ticketOrigen;
    public Instant creado;
}
