package modelo;

public class Administrador extends Empleado {
    public Administrador(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    @Override
    public String getRol() { return "Administrador"; }

    @Override
    public String getDetalleRol() { return "Personal, Proyectos, Unidades, Adicionales y Reportes"; }
}