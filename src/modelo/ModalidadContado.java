package modelo;

public class ModalidadContado implements IModalidadCompra {
    public static final double PORCENTAJE_DESCUENTO = 0.05;
    public static final double PORCENTAJE_INICIAL_MINIMA = 0.20;

    @Override
    public String getNombre() { return "Contado"; }

    @Override
    public double calcularDescuentoOBono(double precioUnidad) {
        return precioUnidad * PORCENTAJE_DESCUENTO;
    }

    @Override
    public double getPorcentajeCuotaInicialMinima() { return PORCENTAJE_INICIAL_MINIMA; }

    @Override
    public boolean requiereDesembolsoBanco() { return false; }

    @Override
    public String getDetalleCondiciones(double precioUnidad) {
        return String.format("Contado: 5%% descuento (S/ %,.2f). Inicial mínima 20%%.", calcularDescuentoOBono(precioUnidad));
    }

    @Override
    public String toString() { return getNombre(); }
}