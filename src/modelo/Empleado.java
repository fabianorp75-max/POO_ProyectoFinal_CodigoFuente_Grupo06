package modelo;

public abstract class Empleado extends Persona {
    protected String usuario;
    protected String contrasena;

    public Empleado(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos);
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public boolean validarCredenciales(String user, String pass) {
        return usuario != null && contrasena != null && usuario.equals(user) && contrasena.equals(pass);
    }

    public abstract String getRol();
    public abstract String getDetalleRol();

    @Override
    public String toString() { return getNombreCompleto() + " (" + getRol() + ")"; }
}