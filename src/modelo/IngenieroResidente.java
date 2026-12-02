package modelo;

public class IngenieroResidente extends Empleado {
    private String numeroCIP;
    private String codigoProyectoCargo;

    public IngenieroResidente(String dni, String nombres, String apellidos, String usuario, String contrasena,
                              String numeroCIP, String codigoProyectoCargo) {
        super(dni, nombres, apellidos, usuario, contrasena);
        this.numeroCIP = numeroCIP;
        this.codigoProyectoCargo = codigoProyectoCargo;
    }

    public String getNumeroCIP() { return numeroCIP; }
    public void setNumeroCIP(String numeroCIP) { this.numeroCIP = numeroCIP; }
    public String getCodigoProyectoCargo() { return codigoProyectoCargo; }
    public void setCodigoProyectoCargo(String codigoProyectoCargo) { this.codigoProyectoCargo = codigoProyectoCargo; }

    @Override
    public String getRol() { return "Ingeniero Residente"; }

    @Override
    public String getDetalleRol() {
        return "CIP: " + numeroCIP + " | Proyecto: " + (codigoProyectoCargo == null || codigoProyectoCargo.isEmpty() ? "Sin asignar" : codigoProyectoCargo);
    }
}