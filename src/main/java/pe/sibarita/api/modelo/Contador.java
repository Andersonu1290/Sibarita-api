package pe.sibarita.api.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Un documento por secuencia: "ticket", "problema", "articulo". Se incrementa con $inc atómico. */
@Document("contadores")
public class Contador {
    @Id public String id;
    public long valor;

    public Contador() {}

    public Contador(String id, long valor) {
        this.id = id;
        this.valor = valor;
    }
}
