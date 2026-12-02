package modelo;

public class ModalidadCreditoHipotecario implements IModalidadCompra {
    public static final double PORCENTAJE_INICIAL_MINIMA = 0.10;

    @Override
    public String getNombre() { return "Crédito Hipotecario"; }

    @Override
    public double calcularDescuentoOBono(double precioUnidad) { return 0.0; }

    @Override
    public double getPorcentajeCuotaInicialMinima() { return PORCENTAJE_INICIAL_MINIMA; }

    @Override
    public boolean requiereDesembolsoBanco() { return true; }

    @Override
    public String getDetalleCondiciones(double precioUnidad) {
        return "Crédito Hipotecario: Inicial mínima 10%. Saldo financiado por entidad bancaria.";
    }

    @Override
    public String toString() { return getNombre(); }
}