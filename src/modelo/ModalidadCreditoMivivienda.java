package modelo;

public class ModalidadCreditoMivivienda implements IModalidadCompra {
    public static final double VALOR_MAXIMO_BBP = 355100.0;
    public static final double BONO_BUEN_PAGADOR = 18000.0;
    public static final double PORCENTAJE_INICIAL_MINIMA = 0.075;

    @Override
    public String getNombre() { return "Crédito Mivivienda"; }

    @Override
    public double calcularDescuentoOBono(double precioUnidad) {
        return (precioUnidad <= VALOR_MAXIMO_BBP) ? BONO_BUEN_PAGADOR : 0.0;
    }

    @Override
    public double getPorcentajeCuotaInicialMinima() { return PORCENTAJE_INICIAL_MINIMA; }

    @Override
    public boolean requiereDesembolsoBanco() { return true; }

    @Override
    public String getDetalleCondiciones(double precioUnidad) {
        if (precioUnidad <= VALOR_MAXIMO_BBP) {
            return String.format("Mivivienda: Aplica Bono del Buen Pagador (S/ %,.2f). Inicial mínima 7.5%%.", BONO_BUEN_PAGADOR);
        }
        return String.format("Mivivienda: Supera tope de S/ %,.2f (sin BBP). Inicial mínima 7.5%%.", VALOR_MAXIMO_BBP);
    }

    @Override
    public String toString() { return getNombre(); }
}