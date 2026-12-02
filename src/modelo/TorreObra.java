package modelo;

import java.time.LocalDate;

public class TorreObra {
    public static final double PESO_ESTRUCTURAS = 0.35;
    public static final double PESO_ALBANILERIA = 0.25;
    public static final double PESO_INSTALACIONES = 0.20;
    public static final double PESO_ACABADOS = 0.20;

    private String nombreTorre;
    private double pctEstructuras;
    private double pctAlbanileria;
    private double pctInstalaciones;
    private double pctAcabados;
    private String dniIngenieroResponsable;
    private String nombreIngenieroResponsable;
    private LocalDate fechaUltimaActualizacion;

    public TorreObra(String nombreTorre) {
        this.nombreTorre = nombreTorre;
        this.dniIngenieroResponsable = "";
        this.nombreIngenieroResponsable = "Sin registro";
        this.fechaUltimaActualizacion = LocalDate.now();
    }

    public double calcularAvancePonderado() {
        return (pctEstructuras * PESO_ESTRUCTURAS)
                + (pctAlbanileria * PESO_ALBANILERIA)
                + (pctInstalaciones * PESO_INSTALACIONES)
                + (pctAcabados * PESO_ACABADOS);
    }

    public boolean estaTerminada() { return calcularAvancePonderado() >= 99.99; }

    public void actualizarAvance(double est, double alb, double inst, double acab, String dniIng, String nomIng) {
        this.pctEstructuras = est;
        this.pctAlbanileria = alb;
        this.pctInstalaciones = inst;
        this.pctAcabados = acab;
        this.dniIngenieroResponsable = dniIng;
        this.nombreIngenieroResponsable = nomIng;
        this.fechaUltimaActualizacion = LocalDate.now();
    }

    public String getNombreTorre() { return nombreTorre; }
    public double getPctEstructuras() { return pctEstructuras; }
    public double getPctAlbanileria() { return pctAlbanileria; }
    public double getPctInstalaciones() { return pctInstalaciones; }
    public double getPctAcabados() { return pctAcabados; }
    public String getDniIngenieroResponsable() { return dniIngenieroResponsable; }
    public String getNombreIngenieroResponsable() { return nombreIngenieroResponsable; }
    public LocalDate getFechaUltimaActualizacion() { return fechaUltimaActualizacion; }
}