package modelo;

public class Proyecto {
    private String codigo;
    private String nombre;
    private String direccion;
    private String distrito;
    private int cantidadTorres;
    private int cantidadPisos;
    private String fechaEstimadaEntrega;

    private UnidadInmobiliaria[] unidades;
    private int cantUnidades;
    private TorreObra[] torres;
    private int cantTorres;
    private Adicional[] adicionales;
    private int cantAdicionales;

    public Proyecto(String codigo, String nombre, String direccion, String distrito,
                    int cantidadTorres, int cantidadPisos, String fechaEstimadaEntrega) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.distrito = distrito;
        this.cantidadTorres = cantidadTorres;
        this.cantidadPisos = cantidadPisos;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;

        this.unidades = new UnidadInmobiliaria[100];
        this.cantUnidades = 0;
        this.torres = new TorreObra[Math.max(cantidadTorres, 1)];
        this.cantTorres = 0;
        for (int i = 0; i < cantidadTorres; i++) {
            torres[cantTorres++] = new TorreObra("Torre " + (char) ('A' + i));
        }
        this.adicionales = new Adicional[30];
        this.cantAdicionales = 0;
    }

    public void sincronizarCantidadTorres(int nuevaCantidad) {
        this.cantidadTorres = nuevaCantidad;
        if (nuevaCantidad > cantTorres) {
            TorreObra[] nuevo = new TorreObra[nuevaCantidad];
            for (int i = 0; i < cantTorres; i++) nuevo[i] = torres[i];
            for (int i = cantTorres; i < nuevaCantidad; i++) nuevo[i] = new TorreObra("Torre " + (char) ('A' + i));
            this.torres = nuevo;
            this.cantTorres = nuevaCantidad;
        }
    }

    public UnidadInmobiliaria buscarUnidadPorCodigo(String codUnidad) {
        for (int i = 0; i < cantUnidades; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(codUnidad)) return unidades[i];
        }
        return null;
    }

    public boolean agregarUnidad(UnidadInmobiliaria unidad) {
        if (buscarUnidadPorCodigo(unidad.getCodigo()) != null) return false;
        if (cantUnidades == unidades.length) {
            UnidadInmobiliaria[] nuevo = new UnidadInmobiliaria[unidades.length * 2];
            for (int i = 0; i < cantUnidades; i++) nuevo[i] = unidades[i];
            unidades = nuevo;
        }
        unidades[cantUnidades++] = unidad;
        return true;
    }

    public boolean reemplazarUnidad(String codigoOriginal, UnidadInmobiliaria nueva) {
        for (int i = 0; i < cantUnidades; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(codigoOriginal)) {
                if (!codigoOriginal.equalsIgnoreCase(nueva.getCodigo()) && buscarUnidadPorCodigo(nueva.getCodigo()) != null) {
                    return false;
                }
                unidades[i] = nueva;
                return true;
            }
        }
        return false;
    }

    public boolean eliminarUnidad(String codUnidad) {
        for (int i = 0; i < cantUnidades; i++) {
            if (unidades[i].getCodigo().equalsIgnoreCase(codUnidad)) {
                for (int j = i; j < cantUnidades - 1; j++) unidades[j] = unidades[j + 1];
                unidades[--cantUnidades] = null;
                return true;
            }
        }
        return false;
    }

    public TorreObra buscarTorre(String nombreTorre) {
        for (int i = 0; i < cantTorres; i++) {
            if (torres[i].getNombreTorre().equalsIgnoreCase(nombreTorre)) return torres[i];
        }
        return null;
    }

    public String[] getNombresTorres() {
        String[] res = new String[cantTorres];
        for (int i = 0; i < cantTorres; i++) res[i] = torres[i].getNombreTorre();
        return res;
    }

    public Adicional buscarAdicionalPorCodigo(String codAd) {
        for (int i = 0; i < cantAdicionales; i++) {
            if (adicionales[i].getCodigo().equalsIgnoreCase(codAd)) return adicionales[i];
        }
        return null;
    }

    public boolean agregarAdicional(Adicional ad) {
        if (buscarAdicionalPorCodigo(ad.getCodigo()) != null) return false;
        if (cantAdicionales == adicionales.length) {
            Adicional[] nuevo = new Adicional[adicionales.length * 2];
            for (int i = 0; i < cantAdicionales; i++) nuevo[i] = adicionales[i];
            adicionales = nuevo;
        }
        adicionales[cantAdicionales++] = ad;
        return true;
    }

    public boolean eliminarAdicional(String codAd) {
        for (int i = 0; i < cantAdicionales; i++) {
            if (adicionales[i].getCodigo().equalsIgnoreCase(codAd)) {
                for (int j = i; j < cantAdicionales - 1; j++) adicionales[j] = adicionales[j + 1];
                adicionales[--cantAdicionales] = null;
                return true;
            }
        }
        return false;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }
    public int getCantidadTorres() { return cantidadTorres; }
    public int getCantidadPisos() { return cantidadPisos; }
    public void setCantidadPisos(int cantidadPisos) { this.cantidadPisos = cantidadPisos; }
    public String getFechaEstimadaEntrega() { return fechaEstimadaEntrega; }
    public void setFechaEstimadaEntrega(String f) { this.fechaEstimadaEntrega = f; }
    public UnidadInmobiliaria[] getUnidades() { return unidades; }
    public int getCantUnidades() { return cantUnidades; }
    public TorreObra[] getTorres() { return torres; }
    public int getCantTorres() { return cantTorres; }
    public Adicional[] getAdicionales() { return adicionales; }
    public int getCantAdicionales() { return cantAdicionales; }

    @Override
    public String toString() { return codigo + " - " + nombre + " (" + distrito + ")"; }
}