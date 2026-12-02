package modelo;

import java.time.LocalDate;

public class ObservacionPostventa {
    public static final String ESTADO_ABIERTA = "Abierta";
    public static final String ESTADO_CERRADA = "Cerrada";

    private String codigo;
    private LocalDate fechaRegistro;
    private String descripcion;
    private String estado;
    private String ingenieroRegistro;
    private LocalDate fechaCierre;
    private String solucion;

    public ObservacionPostventa(String codigo, String descripcion, String ingenieroRegistro) {
        this.codigo = codigo;
        this.fechaRegistro = LocalDate.now();
        this.descripcion = descripcion;
        this.estado = ESTADO_ABIERTA;
        this.ingenieroRegistro = ingenieroRegistro;
        this.solucion = "";
    }

    public void cerrar(String solucion) {
        this.estado = ESTADO_CERRADA;
        this.fechaCierre = LocalDate.now();
        this.solucion = solucion;
    }

    public String getCodigo() { return codigo; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public String getDescripcion() { return descripcion; }
    public String getEstado() { return estado; }
    public String getIngenieroRegistro() { return ingenieroRegistro; }
    public LocalDate getFechaCierre() { return fechaCierre; }
    public String getSolucion() { return solucion; }
}