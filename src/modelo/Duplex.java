package modelo;

public class Duplex extends UnidadInmobiliaria {
    public static final double FACTOR_TERRAZA = 0.50;

    public Duplex(String codigo, String codigoProyecto, String torre, int piso,
                  double areaTechada, double areaLibre, int dormitorios,
                  String vista, double precioBaseM2, String estado) {
        super(codigo, codigoProyecto, torre, piso, areaTechada, areaLibre, dormitorios, vista, precioBaseM2, estado);
    }

    @Override
    public String getTipo() { return "Dúplex"; }

    @Override
    public double calcularPrecio() {
        return (areaTechada * precioBaseM2) + (areaLibre * precioBaseM2 * FACTOR_TERRAZA);
    }

    @Override
    public String getDetalleCalculoPrecio() {
        double tech = areaTechada * precioBaseM2;
        double terr = areaLibre * precioBaseM2 * FACTOR_TERRAZA;
        return String.format("Dúplex -> Techada (%.1f m2): S/ %,.2f | Terraza 50%% (%.1f m2): S/ %,.2f | Total: S/ %,.2f",
                areaTechada, tech, areaLibre, terr, calcularPrecio());
    }
}