package pe.sibarita.api.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("servicios")
public class Servicio {
    @Id public String id;
    public String nombre;
    public String descripcion;
    public String horario;
    public String criticidad; // P1 | P2 | P3
    public int slaMin;
}
