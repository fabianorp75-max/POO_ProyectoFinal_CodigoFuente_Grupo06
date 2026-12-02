package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistorialEstado {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String fechaHora;
    private String estadoAnterior;
    private String estadoNuevo;
    private String usuarioResponsable;
    private String observacion;

    public HistorialEstado(String estadoAnterior, String estadoNuevo, String usuarioResponsable, String observacion) {
        this.fechaHora = LocalDateTime.now().format(FMT);
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.usuarioResponsable = usuarioResponsable;
        this.observacion = observacion;
    }

    public String getFechaHora() { return fechaHora; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public String getUsuarioResponsable() { return usuarioResponsable; }
    public String getObservacion() { return observacion; }
}