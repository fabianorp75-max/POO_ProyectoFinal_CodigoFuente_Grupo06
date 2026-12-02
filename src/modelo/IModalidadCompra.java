package modelo;

public interface IModalidadCompra {
    String getNombre();
    double calcularDescuentoOBono(double precioUnidad);
    double getPorcentajeCuotaInicialMinima();
    boolean requiereDesembolsoBanco();
    String getDetalleCondiciones(double precioUnidad);
}