package modelo;

public abstract class UnidadInmobiliaria implements ICalculable {
    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_SEPARADA = "Separada";
    public static final String ESTADO_VENDIDA = "Vendida";
    public static final String ESTADO_ENTREGADA = "Entregada";

    protected String codigo;
    protected String codigoProyecto;
    protected String torre;
    protected int piso;
    protected double areaTechada;
    protected double areaLibre;
    protected int dormitorios;
    protected String vista;
    protected double precioBaseM2;
    protected String estado;

    public UnidadInmobiliaria(String codigo, String codigoProyecto, String torre, int piso,
                              double areaTechada, double areaLibre, int dormitorios,
                              String vista, double precioBaseM2, String estado) {
        this.codigo = codigo;
        this.codigoProyecto = codigoProyecto;
        this.torre = torre;
        this.piso = piso;
        this.areaTechada = areaTechada;
        this.areaLibre = areaLibre;
        this.dormitorios = dormitorios;
        this.vista = vista;
        this.precioBaseM2 = precioBaseM2;
        this.estado = estado != null ? estado : ESTADO_DISPONIBLE;
    }

    public abstract String getTipo();
    @Override
    public abstract double calcularPrecio();
    public abstract String getDetalleCalculoPrecio();

    public String getCodigo() { return codigo; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public String getTorre() { return torre; }
    public int getPiso() { return piso; }
    public double getAreaTechada() { return areaTechada; }
    public double getAreaLibre() { return areaLibre; }
    public double getAreaTotal() { return areaTechada + areaLibre; }
    public int getDormitorios() { return dormitorios; }
    public String getVista() { return vista; }
    public double getPrecioBaseM2() { return precioBaseM2; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return codigo + " | " + torre + " P" + piso + " (" + getTipo() + ") - " + estado;
    }
}