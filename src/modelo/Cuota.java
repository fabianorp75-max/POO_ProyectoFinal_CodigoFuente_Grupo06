package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Cuota {
    public static final double TASA_MORA_DIARIA = 0.001; // 0.1% diario

    private int numeroCuota;
    private LocalDate fechaVencimiento;
    private double monto;
    private boolean pagada;
    private LocalDate fechaPago;
    private double interesMoratorioPagado;
    private String numeroComprobante;

    public Cuota(int numeroCuota, LocalDate fechaVencimiento, double monto) {
        this.numeroCuota = numeroCuota;
        this.fechaVencimiento = fechaVencimiento;
        this.monto = monto;
        this.pagada = false;
        this.numeroComprobante = "";
    }

    public boolean estaVencida(LocalDate fechaRef) {
        return !pagada && fechaRef.isAfter(fechaVencimiento);
    }

    public long calcularDiasAtraso(LocalDate fechaRef) {
        return (pagada || !fechaRef.isAfter(fechaVencimiento)) ? 0 : ChronoUnit.DAYS.between(fechaVencimiento, fechaRef);
    }

    public double calcularInteresMoratorio(LocalDate fechaRef) {
        long dias = calcularDiasAtraso(fechaRef);
        return dias > 0 ? monto * TASA_MORA_DIARIA * dias : 0.0;
    }

    public void marcarPagada(LocalDate fechaPago, double mora, String numComp) {
        this.pagada = true;
        this.fechaPago = fechaPago;
        this.interesMoratorioPagado = mora;
        this.numeroComprobante = numComp;
    }

    public int getNumeroCuota() { return numeroCuota; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public double getMonto() { return monto; }
    public boolean isPagada() { return pagada; }
    public LocalDate getFechaPago() { return fechaPago; }
    public double getInteresMoratorioPagado() { return interesMoratorioPagado; }
    public String getNumeroComprobante() { return numeroComprobante; }
}