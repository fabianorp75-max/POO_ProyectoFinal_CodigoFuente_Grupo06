package modelo;

public class Penthouse extends UnidadInmobiliaria {
    public static final double FACTOR_AZOTEA = 0.50;
    public static final double RECARGO_AZOTEA_PRIVADA = 0.10;
    public static final double RECARGO_VISTA_EXTERIOR = 0.08;
    public static final double RECARGO_VISTA_INTERIOR = 0.04;

    public Penthouse(String codigo, String codigoProyecto, String torre, int piso,
                     double areaTechada, double areaLibre, int dormitorios,
                     String vista, double precioBaseM2, String estado) {
        super(codigo, codigoProyecto, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioBaseM2, estado);
    }

    @Override
    public String getTipo() { return "Penthouse"; }

    @Override
    public double calcularPrecio() {
        double base = (areaTechada * precioBaseM2) + (areaLibre * precioBaseM2 * FACTOR_AZOTEA);
        double pctVista = "Exterior".equalsIgnoreCase(vista) ? RECARGO_VISTA_EXTERIOR : RECARGO_VISTA_INTERIOR;
        return base + base * (RECARGO_AZOTEA_PRIVADA + pctVista);
    }

    @Override
    public String getDetalleCalculoPrecio() {
        double base = (areaTechada * precioBaseM2) + (areaLibre * precioBaseM2 * FACTOR_AZOTEA);
        double pctVista = "Exterior".equalsIgnoreCase(vista) ? RECARGO_VISTA_EXTERIOR : RECARGO_VISTA_INTERIOR;
        return String.format("Penthouse -> Base: S/ %,.2f | Azotea privada (10%%): S/ %,.2f | Vista %s (%.0f%%): S/ %,.2f | Total: S/ %,.2f",
                base, base * RECARGO_AZOTEA_PRIVADA, vista, pctVista * 100, base * pctVista, calcularPrecio());
    }
}