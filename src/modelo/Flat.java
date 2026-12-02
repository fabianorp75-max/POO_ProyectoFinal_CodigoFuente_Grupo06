package modelo;

public class Flat extends UnidadInmobiliaria {
    public static final double RECARGO_POR_PISO_ALTO = 0.015; // +1.5% por piso desde el 5to

    public Flat(String codigo, String codigoProyecto, String torre, int piso,
                double areaTechada, double areaLibre, int dormitorios,
                String vista, double precioBaseM2, String estado) {
        super(codigo, codigoProyecto, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioBaseM2, estado);
    }

    @Override
    public String getTipo() { return "Flat"; }

    @Override
    public double calcularPrecio() {
        double base = areaTechada * precioBaseM2;
        int pisosRecargo = (piso >= 5) ? (piso - 4) : 0;
        return base + (base * pisosRecargo * RECARGO_POR_PISO_ALTO);
    }

    @Override
    public String getDetalleCalculoPrecio() {
        double base = areaTechada * precioBaseM2;
        int pisosRecargo = (piso >= 5) ? (piso - 4) : 0;
        double recargo = base * pisosRecargo * RECARGO_POR_PISO_ALTO;
        return String.format("Flat -> Base (%.1f m2 x S/ %,.2f): S/ %,.2f | Recargo altura (%d pisos >= 5to): S/ %,.2f | Total: S/ %,.2f",
                areaTechada, precioBaseM2, base, pisosRecargo, recargo, calcularPrecio());
    }
}