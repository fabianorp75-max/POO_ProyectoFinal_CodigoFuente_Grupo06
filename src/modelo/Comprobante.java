package modelo;

import java.time.LocalDate;

public class Comprobante implements IFacturable {
    private String numeroCorrelativo;
    private String tipo; // Boleta o Factura
    private LocalDate fechaEmision;
    private String numeroContrato;
    private String codigoProyecto;
    private String concepto;
    private String dniCliente;
    private String nombreCliente;
    private String ruc;
    private String razonSocial;

    private double montoCapitalPagado;
    private double montoInteresMora;
    private double proporcionUnidades;
    private double proporcionAdicionales;
    private double proporcionPaquetes;

    public Comprobante(String numeroCorrelativo, String tipo, LocalDate fechaEmision,
                       String numeroContrato, String codigoProyecto, String concepto,
                       String dniCliente, String nombreCliente, String ruc, String razonSocial,
                       double montoCapitalPagado, double montoInteresMora,
                       double propU, double propA, double propP) {
        this.numeroCorrelativo = numeroCorrelativo;
        this.tipo = tipo;
        this.fechaEmision = fechaEmision;
        this.numeroContrato = numeroContrato;
        this.codigoProyecto = codigoProyecto;
        this.concepto = concepto;
        this.dniCliente = dniCliente;
        this.nombreCliente = nombreCliente;
        this.ruc = ruc != null ? ruc : "";
        this.razonSocial = razonSocial != null ? razonSocial : "";
        this.montoCapitalPagado = montoCapitalPagado;
        this.montoInteresMora = montoInteresMora;
        this.proporcionUnidades = propU;
        this.proporcionAdicionales = propA;
        this.proporcionPaquetes = propP;
    }

    @Override
    public double calcularValorTerreno() {
        double sub = montoCapitalPagado / (1.0 + (PORCENTAJE_CONSTRUCCION * TASA_IGV));
        return sub * PORCENTAJE_TERRENO;
    }

    @Override
    public double calcularBaseConstruccion() {
        double sub = montoCapitalPagado / (1.0 + (PORCENTAJE_CONSTRUCCION * TASA_IGV));
        return sub * PORCENTAJE_CONSTRUCCION;
    }

    @Override
    public double calcularIGV() { return calcularBaseConstruccion() * TASA_IGV; }

    @Override
    public double calcularTotal() { return montoCapitalPagado + montoInteresMora; }

    public String generarTextoComprobante() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("    CONSTRUCTORA E INMOBILIARIA LIMA SUR S.A.C.\n");
        sb.append("====================================================\n");
        sb.append("COMPROBANTE : ").append(tipo.toUpperCase()).append(" N° ").append(numeroCorrelativo).append("\n");
        sb.append("FECHA       : ").append(fechaEmision).append("\n");
        sb.append("CONTRATO    : ").append(numeroContrato).append(" | PROYECTO: ").append(codigoProyecto).append("\n");
        sb.append("CLIENTE     : ").append(nombreCliente).append(" (DNI: ").append(dniCliente).append(")\n");
        if ("Factura".equalsIgnoreCase(tipo)) {
            sb.append("RUC         : ").append(ruc).append("\n");
            sb.append("RAZÓN SOCIAL: ").append(razonSocial).append("\n");
        }
        sb.append("----------------------------------------------------\n");
        sb.append("CONCEPTO    : ").append(concepto).append("\n");
        sb.append(String.format("Valor Terreno (50%% No Gravado) : S/ %,.2f\n", calcularValorTerreno()));
        sb.append(String.format("Base Construcción (50%% Gravado): S/ %,.2f\n", calcularBaseConstruccion()));
        sb.append(String.format("IGV (18%% solo construcción)    : S/ %,.2f\n", calcularIGV()));
        sb.append(String.format("Intereses Moratorios           : S/ %,.2f\n", montoInteresMora));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("TOTAL PAGADO                   : S/ %,.2f\n", calcularTotal()));
        sb.append("====================================================");
        return sb.toString();
    }

    public String getNumeroCorrelativo() { return numeroCorrelativo; }
    public String getTipo() { return tipo; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public String getNumeroContrato() { return numeroContrato; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public String getConcepto() { return concepto; }
    public double getMontoInteresMora() { return montoInteresMora; }
    public double getIngresoUnidades() { return montoCapitalPagado * proporcionUnidades; }
    public double getIngresoAdicionales() { return montoCapitalPagado * proporcionAdicionales; }
    public double getIngresoPaquetes() { return montoCapitalPagado * proporcionPaquetes; }
}