package modelo;

public interface IFacturable {
    double TASA_IGV = 0.18;
    double PORCENTAJE_TERRENO = 0.50;
    double PORCENTAJE_CONSTRUCCION = 0.50;

    double calcularValorTerreno();
    double calcularBaseConstruccion();
    double calcularIGV();
    double calcularTotal();
}