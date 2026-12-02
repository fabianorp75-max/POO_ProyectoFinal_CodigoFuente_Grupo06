package modelo;

public class PaquetePromocional implements ICalculable {
    private String codigo;
    private String codigoProyecto;
    private String nombre;
    private Adicional[] adicionalesIncluidos;
    private int cantAdicionales;
    private double precioPromocional;

    public PaquetePromocional(String codigo, String codigoProyecto, String nombre, double precioPromocional) {
        this.codigo = codigo;
        this.codigoProyecto = codigoProyecto;
        this.nombre = nombre;
        this.precioPromocional = precioPromocional;
        this.adicionalesIncluidos = new Adicional[20];
        this.cantAdicionales = 0;
    }

    public void agregarAdicional(Adicional ad) {
        if (cantAdicionales == adicionalesIncluidos.length) {
            Adicional[] nuevo = new Adicional[adicionalesIncluidos.length * 2];
            for (int i = 0; i < cantAdicionales; i++) nuevo[i] = adicionalesIncluidos[i];
            adicionalesIncluidos = nuevo;
        }
        adicionalesIncluidos[cantAdicionales++] = ad;
    }

    public void limpiarAdicionales() {
        this.adicionalesIncluidos = new Adicional[20];
        this.cantAdicionales = 0;
    }

    @Override
    public double calcularPrecio() { return precioPromocional; }

    public double calcularPrecioRegularSinPromo() {
        double s = 0;
        for (int i = 0; i < cantAdicionales; i++) s += adicionalesIncluidos[i].getPrecio();
        return s;
    }

    public String getResumenAdicionales() {
        if (cantAdicionales == 0) return "Ninguno";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantAdicionales; i++) {
            if (i > 0) sb.append(", ");
            sb.append(adicionalesIncluidos[i].getNombre());
        }
        return sb.toString();
    }

    public String getCodigo() { return codigo; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Adicional[] getAdicionalesIncluidos() { return adicionalesIncluidos; }
    public int getCantAdicionales() { return cantAdicionales; }
    public double getPrecioPromocional() { return precioPromocional; }
    public void setPrecioPromocional(double precioPromocional) { this.precioPromocional = precioPromocional; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + String.format(" (Promo: S/ %,.2f)", precioPromocional);
    }
}