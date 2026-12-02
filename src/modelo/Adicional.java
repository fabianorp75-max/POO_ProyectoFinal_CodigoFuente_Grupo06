package modelo;

public class Adicional implements ICalculable {
    private String codigo;
    private String codigoProyecto;
    private String nombre;
    private double precio;
    private int cantidadDisponible;

    public Adicional(String codigo, String codigoProyecto, String nombre, double precio, int cantidadDisponible) {
        this.codigo = codigo;
        this.codigoProyecto = codigoProyecto;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidadDisponible = cantidadDisponible;
    }

    @Override
    public double calcularPrecio() { return precio; }

    public boolean descontarStock(int cantidad) {
        if (cantidadDisponible >= cantidad) {
            cantidadDisponible -= cantidad;
            return true;
        }
        return false;
    }

    public void devolverStock(int cantidad) { cantidadDisponible += cantidad; }

    public String getCodigo() { return codigo; }
    public String getCodigoProyecto() { return codigoProyecto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(int cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + String.format(" (S/ %,.2f | Stock: %d)", precio, cantidadDisponible);
    }
}