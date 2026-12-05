package pe.sibarita.api.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Los ticketIds NO se guardan: se calculan desde tickets.problemaId. */
@Document("problemas")
public class Problema {
    @Id public String id;
    public String titulo;
    public String causaRaiz;
    public String estado; // En análisis | En implementación | En validación
}
