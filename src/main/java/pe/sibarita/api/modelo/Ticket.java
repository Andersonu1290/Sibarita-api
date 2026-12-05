package pe.sibarita.api.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document("tickets")
public class Ticket {
    @Id public String id;
    public Instant creado;
    public String reportante;
    public String area;
    public String servicioId;
    public String canal;
    public String descripcion;
    public String impacto;
    public String urgencia;
    public String prioridad;
    public String estado;
    public String nivel;
    public String responsable;
    public int slaMin;
    public Instant venceSla;
    public String solucion;
    public Instant resueltoEn;
    public Instant cerradoEn;
    public String problemaId;
    /** No sale en el JSON del ticket: el detalle lo entrega aparte, con ticketId. */
    @JsonIgnore public List<EntradaHistorial> historial = new ArrayList<>();
}
