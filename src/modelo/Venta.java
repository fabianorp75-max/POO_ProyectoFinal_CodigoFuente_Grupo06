package modelo;

import java.time.LocalDate;

public class Venta {
    public static final String ESTADO_SEPARADA = "Separada";
    public static final String ESTADO_CONTRATO_FIRMADO = "Contrato Firmado";
    public static final String ESTADO_EN_MOROSIDAD = "En Morosidad";
    public static final String ESTADO_ENTREGADA = "Entregada";
    public static final String ESTADO_DESISTIDA = "Desistida";

    private String numeroContrato;
    private LocalDate fechaRegistro;
    private LocalDate fechaVencimientoSeparacion;

    private Cliente cliente;
    private AsesorInmobiliario asesor;
    private Proyecto proyecto;
    private UnidadInmobiliaria unidad;

    private String[] copropietarios;
    private int cantCopropietarios;
    private Adicional[] adicionales;
    private int cantAdicionales;
    private PaquetePromocional[] paquetes;
    private int cantPaquetes;

    private double precioUnidad;
    private double totalAdicionales;
    private double totalPaquetes;
    private double descuentoOBono;
    private double subtotalSinIGV;
    private double valorTerrenoNoGravado;
    private double baseConstruccionGravada;
    private double montoIGV;
    private double precioTotalConIGV;

    private double montoSeparacion;
    private boolean separacionPagada;
    private double cuotaInicialTotal;
    private boolean cuotaInicialPagada;
    private double montoDesembolsoBanco;
    private boolean desembolsoBancoPagado;

    private int numeroCuotasDirectas;
    private Cuota[] cronograma;
    private int cantCuotas;

    private String estado;
    private double totalInteresesMoraPagados;

    private HistorialEstado[] historial;
    private int cantHistorial;
    private ObservacionPostventa[] observacionesPostventa;
    private int cantObservaciones;

    public Venta(String numeroContrato, LocalDate fechaRegistro, Cliente cliente, AsesorInmobiliario asesor,
                 Proyecto proyecto, UnidadInmobiliaria unidad,
                 String[] copropietarios, int cantCopropietarios,
                 Adicional[] adicionales, int cantAdicionales,
                 PaquetePromocional[] paquetes, int cantPaquetes,
                 double montoSeparacion, double cuotaInicialTotal, double montoDesembolsoBanco,
                 int numeroCuotasDirectas) {
        this.numeroContrato = numeroContrato;
        this.fechaRegistro = fechaRegistro;
        this.fechaVencimientoSeparacion = fechaRegistro.plusDays(15);
        this.cliente = cliente;
        this.asesor = asesor;
        this.proyecto = proyecto;
        this.unidad = unidad;

        this.copropietarios = new String[Math.max(cantCopropietarios, 5)];
        this.cantCopropietarios = cantCopropietarios;
        for (int i = 0; i < cantCopropietarios; i++) this.copropietarios[i] = copropietarios[i];

        this.adicionales = new Adicional[Math.max(cantAdicionales, 5)];
        this.cantAdicionales = cantAdicionales;
        for (int i = 0; i < cantAdicionales; i++) this.adicionales[i] = adicionales[i];

        this.paquetes = new PaquetePromocional[Math.max(cantPaquetes, 5)];
        this.cantPaquetes = cantPaquetes;
        for (int i = 0; i < cantPaquetes; i++) this.paquetes[i] = paquetes[i];

        this.montoSeparacion = montoSeparacion;
        this.cuotaInicialTotal = cuotaInicialTotal;
        this.montoDesembolsoBanco = montoDesembolsoBanco;
        this.numeroCuotasDirectas = numeroCuotasDirectas;
        this.estado = ESTADO_SEPARADA;
        this.historial = new HistorialEstado[20];
        this.observacionesPostventa = new ObservacionPostventa[20];

        calcularTotales();
        generarCronograma();
    }

    private void calcularTotales() {
        this.precioUnidad = unidad.calcularPrecio();
        this.totalAdicionales = 0;
        for (int i = 0; i < cantAdicionales; i++) totalAdicionales += adicionales[i].calcularPrecio();
        this.totalPaquetes = 0;
        for (int i = 0; i < cantPaquetes; i++) totalPaquetes += paquetes[i].calcularPrecio();
        this.descuentoOBono = cliente.getModalidadCompra().calcularDescuentoOBono(precioUnidad);

        this.subtotalSinIGV = Math.max(0.0, precioUnidad + totalAdicionales + totalPaquetes - descuentoOBono);
        this.valorTerrenoNoGravado = subtotalSinIGV * IFacturable.PORCENTAJE_TERRENO;
        this.baseConstruccionGravada = subtotalSinIGV * IFacturable.PORCENTAJE_CONSTRUCCION;
        this.montoIGV = baseConstruccionGravada * IFacturable.TASA_IGV;
        this.precioTotalConIGV = subtotalSinIGV + montoIGV;
    }

    private void generarCronograma() {
        double saldoDirecto = Math.max(0.0, precioTotalConIGV - cuotaInicialTotal - montoDesembolsoBanco);
        this.cronograma = new Cuota[numeroCuotasDirectas];
        this.cantCuotas = numeroCuotasDirectas;
        double montoCuota = (numeroCuotasDirectas > 0) ? (saldoDirecto / numeroCuotasDirectas) : 0.0;
        for (int i = 0; i < numeroCuotasDirectas; i++) {
            cronograma[i] = new Cuota(i + 1, fechaRegistro.plusMonths(i + 1), montoCuota);
        }
    }

    public boolean esInmutable() {
        return ESTADO_ENTREGADA.equals(estado) || ESTADO_DESISTIDA.equals(estado);
    }

    public void agregarHistorial(String ant, String nuevoEst, String usuario, String obs) {
        if (cantHistorial == historial.length) {
            HistorialEstado[] arr = new HistorialEstado[historial.length * 2];
            for (int i = 0; i < cantHistorial; i++) arr[i] = historial[i];
            historial = arr;
        }
        historial[cantHistorial++] = new HistorialEstado(ant, nuevoEst, usuario, obs);
    }

    public void agregarObservacionPostventa(ObservacionPostventa obs) {
        if (cantObservaciones == observacionesPostventa.length) {
            ObservacionPostventa[] arr = new ObservacionPostventa[observacionesPostventa.length * 2];
            for (int i = 0; i < cantObservaciones; i++) arr[i] = observacionesPostventa[i];
            observacionesPostventa = arr;
        }
        observacionesPostventa[cantObservaciones++] = obs;
    }

    public ObservacionPostventa buscarObservacion(String cod) {
        for (int i = 0; i < cantObservaciones; i++) {
            if (observacionesPostventa[i].getCodigo().equalsIgnoreCase(cod)) return observacionesPostventa[i];
        }
        return null;
    }

    public double getSaldoCuotaInicialPorPagar() {
        if (cuotaInicialPagada) return 0.0;
        return separacionPagada ? Math.max(0.0, cuotaInicialTotal - montoSeparacion) : cuotaInicialTotal;
    }

    public double getTotalCapitalPagado() {
        double p = 0.0;
        if (cuotaInicialPagada) p += cuotaInicialTotal;
        else if (separacionPagada) p += montoSeparacion;
        for (int i = 0; i < cantCuotas; i++) {
            if (cronograma[i].isPagada()) p += cronograma[i].getMonto();
        }
        if (desembolsoBancoPagado) p += montoDesembolsoBanco;
        return p;
    }

    public double getSaldoPendiente() {
        double s = precioTotalConIGV - getTotalCapitalPagado();
        return s < 0.05 ? 0.0 : s;
    }

    public int contarCuotasVencidas(LocalDate ref) {
        if (esInmutable()) return 0;
        int c = 0;
        for (int i = 0; i < cantCuotas; i++) if (cronograma[i].estaVencida(ref)) c++;
        return c;
    }

    public double calcularMontoCuotasVencidas(LocalDate ref) {
        double s = 0;
        for (int i = 0; i < cantCuotas; i++) if (cronograma[i].estaVencida(ref)) s += cronograma[i].getMonto();
        return s;
    }

    public double calcularMoraAcumuladaVencida(LocalDate ref) {
        double s = 0;
        for (int i = 0; i < cantCuotas; i++) if (cronograma[i].estaVencida(ref)) s += cronograma[i].calcularInteresMoratorio(ref);
        return s;
    }

    public long calcularMaxDiasAtraso(LocalDate ref) {
        long max = 0;
        for (int i = 0; i < cantCuotas; i++) {
            long d = cronograma[i].calcularDiasAtraso(ref);
            if (d > max) max = d;
        }
        return max;
    }

    public double getProporcionUnidades() {
        double b = precioUnidad + totalAdicionales + totalPaquetes;
        return b > 0 ? precioUnidad / b : 1.0;
    }

    public double getProporcionAdicionales() {
        double b = precioUnidad + totalAdicionales + totalPaquetes;
        return b > 0 ? totalAdicionales / b : 0.0;
    }

    public double getProporcionPaquetes() {
        double b = precioUnidad + totalAdicionales + totalPaquetes;
        return b > 0 ? totalPaquetes / b : 0.0;
    }

    public String getResumenCopropietarios() {
        if (cantCopropietarios == 0) return "Ninguno";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantCopropietarios; i++) {
            if (i > 0) sb.append(", ");
            sb.append(copropietarios[i]);
        }
        return sb.toString();
    }

    public String generarEstadoCuentaTexto(LocalDate fechaRef) {
        StringBuilder sb = new StringBuilder();
        sb.append("=================================================================\n");
        sb.append("                    ESTADO DE CUENTA DEL CLIENTE\n");
        sb.append("=================================================================\n");
        sb.append("Contrato         : ").append(numeroContrato).append(" | Estado: ").append(estado).append("\n");
        sb.append("Fecha Registro   : ").append(fechaRegistro).append(" | Venc. Separación: ").append(fechaVencimientoSeparacion).append("\n");
        sb.append("Cliente          : ").append(cliente.getNombreCompleto()).append(" (DNI: ").append(cliente.getDni()).append(")\n");
        sb.append("Modalidad        : ").append(cliente.getModalidadCompra().getNombre()).append("\n");
        sb.append("Copropietarios   : ").append(getResumenCopropietarios()).append("\n");
        sb.append("Proyecto / Unidad: ").append(proyecto.getNombre()).append(" - ").append(unidad.getCodigo())
          .append(" (").append(unidad.getTorre()).append(", Piso ").append(unidad.getPiso()).append(", ").append(unidad.getTipo()).append(")\n");
        sb.append("Asesor           : ").append(asesor.getNombreCompleto()).append("\n");
        sb.append("-----------------------------------------------------------------\n");
        sb.append(String.format("Precio Unidad (%s)          : S/ %,.2f\n", unidad.getTipo(), precioUnidad));
        sb.append(String.format("Total Adicionales (%d)       : S/ %,.2f\n", cantAdicionales, totalAdicionales));
        sb.append(String.format("Total Paquetes Promo (%d)    : S/ %,.2f\n", cantPaquetes, totalPaquetes));
        sb.append(String.format("(-) Descuento / Bono BBP     : S/ %,.2f\n", descuentoOBono));
        sb.append(String.format("Subtotal sin IGV             : S/ %,.2f\n", subtotalSinIGV));
        sb.append(String.format("  - Terreno (50%% No Gravado) : S/ %,.2f\n", valorTerrenoNoGravado));
        sb.append(String.format("  - Construcción (50%% Grav.) : S/ %,.2f\n", baseConstruccionGravada));
        sb.append(String.format("(+) IGV (18%% construcción)   : S/ %,.2f\n", montoIGV));
        sb.append(String.format("PRECIO TOTAL DE VENTA        : S/ %,.2f\n", precioTotalConIGV));
        sb.append("-----------------------------------------------------------------\n");
        sb.append(String.format("Separación                   : S/ %,.2f [%s]\n", montoSeparacion, separacionPagada ? "PAGADA" : "PENDIENTE"));
        sb.append(String.format("Cuota Inicial Total          : S/ %,.2f [%s]\n", cuotaInicialTotal, cuotaInicialPagada ? "PAGADA" : "PENDIENTE"));
        if (montoDesembolsoBanco > 0) {
            sb.append(String.format("Desembolso Bancario          : S/ %,.2f [%s]\n", montoDesembolsoBanco, desembolsoBancoPagado ? "DESEMBOLSADO" : "PENDIENTE"));
        }
        sb.append(String.format("Total Capital Pagado         : S/ %,.2f\n", getTotalCapitalPagado()));
        sb.append(String.format("SALDO PENDIENTE DE CAPITAL   : S/ %,.2f\n", getSaldoPendiente()));
        sb.append(String.format("Cuotas Vencidas (%s) : %d (Mora actual: S/ %,.2f)\n",
                fechaRef, contarCuotasVencidas(fechaRef), calcularMoraAcumuladaVencida(fechaRef)));
        sb.append(String.format("Intereses Moratorios Pagados : S/ %,.2f\n", totalInteresesMoraPagados));
        sb.append("=================================================================");
        return sb.toString();
    }

    public String getNumeroContrato() { return numeroContrato; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public LocalDate getFechaVencimientoSeparacion() { return fechaVencimientoSeparacion; }
    public Cliente getCliente() { return cliente; }
    public AsesorInmobiliario getAsesor() { return asesor; }
    public Proyecto getProyecto() { return proyecto; }
    public UnidadInmobiliaria getUnidad() { return unidad; }
    public Adicional[] getAdicionales() { return adicionales; }
    public int getCantAdicionales() { return cantAdicionales; }
    public PaquetePromocional[] getPaquetes() { return paquetes; }
    public int getCantPaquetes() { return cantPaquetes; }
    public double getPrecioTotalConIGV() { return precioTotalConIGV; }
    public double getMontoSeparacion() { return montoSeparacion; }
    public boolean isSeparacionPagada() { return separacionPagada; }
    public void setSeparacionPagada(boolean b) { this.separacionPagada = b; }
    public double getCuotaInicialTotal() { return cuotaInicialTotal; }
    public boolean isCuotaInicialPagada() { return cuotaInicialPagada; }
    public void setCuotaInicialPagada(boolean b) { this.cuotaInicialPagada = b; }
    public double getMontoDesembolsoBanco() { return montoDesembolsoBanco; }
    public boolean isDesembolsoBancoPagado() { return desembolsoBancoPagado; }
    public void setDesembolsoBancoPagado(boolean b) { this.desembolsoBancoPagado = b; }
    public Cuota[] getCronograma() { return cronograma; }
    public int getCantCuotas() { return cantCuotas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public void sumarInteresesMoraPagados(double m) { this.totalInteresesMoraPagados += m; }
    public HistorialEstado[] getHistorial() { return historial; }
    public int getCantHistorial() { return cantHistorial; }
    public ObservacionPostventa[] getObservacionesPostventa() { return observacionesPostventa; }
    public int getCantObservaciones() { return cantObservaciones; }

    @Override
    public String toString() {
        return numeroContrato + " - " + cliente.getNombreCompleto() + " (" + unidad.getCodigo() + " - " + estado + ")";
    }
}