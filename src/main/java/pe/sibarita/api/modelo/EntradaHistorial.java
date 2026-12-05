package pe.sibarita.api.modelo;

import java.time.Instant;

/** Va incrustada dentro del ticket. No guarda ticketId: la API lo agrega al armar el detalle. */
public class EntradaHistorial {
    public Instant fecha;
    public String autor;
    public String accion;

    public EntradaHistorial() {}

    public EntradaHistorial(Instant fecha, String autor, String accion) {
        this.fecha = fecha;
        this.autor = autor;
        this.accion = accion;
    }
}
