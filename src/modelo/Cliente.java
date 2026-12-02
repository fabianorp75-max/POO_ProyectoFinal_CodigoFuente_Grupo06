package modelo;

public class Cliente extends Persona {
    private String estadoCivil;
    private String dniConyuge;
    private String nombreConyuge;
    private String telefono;
    private String correo;
    private double ingresoMensualFamiliar;
    private IModalidadCompra modalidadCompra;

    public Cliente(String dni, String nombres, String apellidos, String estadoCivil,
                   String dniConyuge, String nombreConyuge, String telefono, String correo,
                   double ingresoMensualFamiliar, IModalidadCompra modalidadCompra) {
        super(dni, nombres, apellidos);
        this.estadoCivil = estadoCivil;
        this.dniConyuge = dniConyuge != null ? dniConyuge : "";
        this.nombreConyuge = nombreConyuge != null ? nombreConyuge : "";
        this.telefono = telefono;
        this.correo = correo;
        this.ingresoMensualFamiliar = ingresoMensualFamiliar;
        this.modalidadCompra = modalidadCompra;
    }

    public String getEstadoCivil() { return estadoCivil; }
    public String getDniConyuge() { return dniConyuge; }
    public String getNombreConyuge() { return nombreConyuge; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public double getIngresoMensualFamiliar() { return ingresoMensualFamiliar; }
    public IModalidadCompra getModalidadCompra() { return modalidadCompra; }
    public double getCapacidadPagoMensual() { return ingresoMensualFamiliar * 0.30; }

    @Override
    public String toString() {
        return dni + " - " + getNombreCompleto() + " [" + modalidadCompra.getNombre() + "]";
    }
}