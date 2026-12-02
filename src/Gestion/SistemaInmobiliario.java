package Gestion;

import modelo.*;
import java.time.LocalDate;

public class SistemaInmobiliario {
    private Empleado[] empleados = new Empleado[30];
    private int cantEmpleados = 0;

    private Proyecto[] proyectos = new Proyecto[20];
    private int cantProyectos = 0;

    private PaquetePromocional[] paquetes = new PaquetePromocional[30];
    private int cantPaquetes = 0;

    private Cliente[] clientes = new Cliente[100];
    private int cantClientes = 0;

    private Venta[] ventas = new Venta[100];
    private int cantVentas = 0;

    private Comprobante[] comprobantes = new Comprobante[300];
    private int cantComprobantes = 0;

    private int correlativoContrato = 1;
    private int correlativoBoleta = 1;
    private int correlativoFactura = 1;
    private int correlativoObs = 1;
    private Empleado usuarioActual;

    public SistemaInmobiliario() {
        cargarDatosIniciales();
    }

    // ==================== RF09: SEGURIDAD ====================
    public Empleado autenticar(String usuario, String contrasena) {
        if (usuario == null || contrasena == null) return null;
        for (int i = 0; i < cantEmpleados; i++) {
            if (empleados[i].validarCredenciales(usuario.trim(), contrasena)) {
                usuarioActual = empleados[i];
                return empleados[i];
            }
        }
        return null;
    }

    public void cerrarSesion() { usuarioActual = null; }
    public Empleado getUsuarioActual() { return usuarioActual; }

    // ==================== RF01: PERSONAL ====================
    public Empleado buscarEmpleadoPorDni(String dni) {
        for (int i = 0; i < cantEmpleados; i++) if (empleados[i].getDni().equalsIgnoreCase(dni)) return empleados[i];
        return null;
    }

    public Empleado buscarEmpleadoPorUsuario(String user) {
        for (int i = 0; i < cantEmpleados; i++) if (empleados[i].getUsuario().equalsIgnoreCase(user)) return empleados[i];
        return null;
    }

    public String registrarEmpleado(Empleado emp) {
        if (emp.getDni().trim().isEmpty() || emp.getNombres().trim().isEmpty()
                || emp.getApellidos().trim().isEmpty() || emp.getUsuario().trim().isEmpty() || emp.getContrasena().trim().isEmpty()) {
            return "Todos los campos obligatorios deben estar completos.";
        }
        if (buscarEmpleadoPorDni(emp.getDni()) != null) return "Ya existe un empleado con el DNI " + emp.getDni() + ".";
        if (buscarEmpleadoPorUsuario(emp.getUsuario()) != null) return "El usuario '" + emp.getUsuario() + "' ya existe.";
        if (emp instanceof IngenieroResidente && ((IngenieroResidente) emp).getNumeroCIP().trim().isEmpty()) {
            return "El número CIP es obligatorio para un Ingeniero Residente.";
        }
        if (cantEmpleados == empleados.length) {
            Empleado[] nuevo = new Empleado[empleados.length * 2];
            for (int i = 0; i < cantEmpleados; i++) nuevo[i] = empleados[i];
            empleados = nuevo;
        }
        empleados[cantEmpleados++] = emp;
        return null;
    }

    public String modificarEmpleado(String dniOriginal, Empleado nuevoEmp) {
        int idx = -1;
        for (int i = 0; i < cantEmpleados; i++) if (empleados[i].getDni().equalsIgnoreCase(dniOriginal)) { idx = i; break; }
        if (idx == -1) return "Empleado no encontrado.";
        if (!dniOriginal.equalsIgnoreCase(nuevoEmp.getDni()) && buscarEmpleadoPorDni(nuevoEmp.getDni()) != null) {
            return "Ya existe otro empleado con el DNI " + nuevoEmp.getDni() + ".";
        }
        Empleado otro = buscarEmpleadoPorUsuario(nuevoEmp.getUsuario());
        if (otro != null && !otro.getDni().equalsIgnoreCase(dniOriginal)) return "Usuario ya usado por otro empleado.";
        empleados[idx] = nuevoEmp;
        if (usuarioActual != null && usuarioActual.getDni().equalsIgnoreCase(dniOriginal)) usuarioActual = nuevoEmp;
        return null;
    }

    public String eliminarEmpleado(String dni) {
        if (usuarioActual != null && usuarioActual.getDni().equalsIgnoreCase(dni)) return "No puede eliminar al usuario con sesión activa.";
        for (int i = 0; i < cantEmpleados; i++) {
            if (empleados[i].getDni().equalsIgnoreCase(dni)) {
                for (int j = i; j < cantEmpleados - 1; j++) empleados[j] = empleados[j + 1];
                empleados[--cantEmpleados] = null;
                return null;
            }
        }
        return "Empleado no encontrado.";
    }

    // ==================== RF02: PROYECTOS Y UNIDADES ====================
    public Proyecto buscarProyectoPorCodigo(String codigo) {
        for (int i = 0; i < cantProyectos; i++) if (proyectos[i].getCodigo().equalsIgnoreCase(codigo)) return proyectos[i];
        return null;
    }

    public String registrarProyecto(Proyecto p) {
        if (p.getCodigo().trim().isEmpty() || p.getNombre().trim().isEmpty() || p.getDistrito().trim().isEmpty()) {
            return "Complete los campos obligatorios del proyecto.";
        }
        if (p.getCantidadTorres() <= 0 || p.getCantidadPisos() <= 0) return "Torres y pisos deben ser mayores a cero.";
        if (buscarProyectoPorCodigo(p.getCodigo()) != null) return "Ya existe un proyecto con el código " + p.getCodigo() + ".";
        if (cantProyectos == proyectos.length) {
            Proyecto[] nuevo = new Proyecto[proyectos.length * 2];
            for (int i = 0; i < cantProyectos; i++) nuevo[i] = proyectos[i];
            proyectos = nuevo;
        }
        proyectos[cantProyectos++] = p;
        return null;
    }

    public String modificarProyecto(String cod, String nom, String dir, String dist, int torres, int pisos, String fecha) {
        Proyecto p = buscarProyectoPorCodigo(cod);
        if (p == null) return "Proyecto no encontrado.";
        p.setNombre(nom); p.setDireccion(dir); p.setDistrito(dist);
        p.sincronizarCantidadTorres(torres); p.setCantidadPisos(pisos); p.setFechaEstimadaEntrega(fecha);
        return null;
    }

    public String eliminarProyecto(String cod) {
        for (int i = 0; i < cantVentas; i++) {
            if (ventas[i].getProyecto().getCodigo().equalsIgnoreCase(cod)) return "El proyecto tiene ventas asociadas.";
        }
        for (int i = 0; i < cantProyectos; i++) {
            if (proyectos[i].getCodigo().equalsIgnoreCase(cod)) {
                for (int j = i; j < cantProyectos - 1; j++) proyectos[j] = proyectos[j + 1];
                proyectos[--cantProyectos] = null;
                return null;
            }
        }
        return "Proyecto no encontrado.";
    }

    public UnidadInmobiliaria crearInstanciaUnidad(String tipo, String codigo, String codProy, String torre, int piso,
                                                   double areaTech, double areaLib, int dorms, String vista, double precioM2, String est) {
        if ("Dúplex".equalsIgnoreCase(tipo) || "Duplex".equalsIgnoreCase(tipo))
            return new Duplex(codigo, codProy, torre, piso, areaTech, areaLib, dorms, vista, precioM2, est);
        if ("Penthouse".equalsIgnoreCase(tipo))
            return new Penthouse(codigo, codProy, torre, piso, areaTech, areaLib, dorms, vista, precioM2, est);
        return new Flat(codigo, codProy, torre, piso, areaTech, areaLib, dorms, vista, precioM2, est);
    }

    public String registrarUnidadEnProyecto(String codProy, UnidadInmobiliaria u) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        if (p == null) return "Proyecto no encontrado.";
        if (u.getPiso() <= 0 || u.getPiso() > p.getCantidadPisos()) return "El piso debe estar entre 1 y " + p.getCantidadPisos() + ".";
        if (u.getAreaTechada() <= 0 || u.getPrecioBaseM2() <= 0) return "Área techada y precio por m2 deben ser > 0.";
        if (!p.agregarUnidad(u)) return "Ya existe la unidad " + u.getCodigo() + " en este proyecto.";
        return null;
    }

    public String modificarUnidadEnProyecto(String codProy, String codOriginal, UnidadInmobiliaria nueva) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        if (p == null) return "Proyecto no encontrado.";
        UnidadInmobiliaria actual = p.buscarUnidadPorCodigo(codOriginal);
        if (actual == null) return "Unidad no encontrada.";
        if (!UnidadInmobiliaria.ESTADO_DISPONIBLE.equals(actual.getEstado())) return "Solo se modifican unidades Disponibles.";
        return p.reemplazarUnidad(codOriginal, nueva) ? null : "El nuevo código ya existe en el proyecto.";
    }

    public String eliminarUnidadDeProyecto(String codProy, String codUnidad) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        if (p == null) return "Proyecto no encontrado.";
        UnidadInmobiliaria u = p.buscarUnidadPorCodigo(codUnidad);
        if (u == null) return "Unidad no encontrada.";
        if (!UnidadInmobiliaria.ESTADO_DISPONIBLE.equals(u.getEstado())) return "No se puede eliminar una unidad " + u.getEstado() + ".";
        p.eliminarUnidad(codUnidad);
        return null;
    }

    // ==================== RF03: CLIENTES ====================
    public IModalidadCompra crearModalidad(String nombre) {
        if ("Contado".equalsIgnoreCase(nombre)) return new ModalidadContado();
        if ("Crédito Mivivienda".equalsIgnoreCase(nombre)) return new ModalidadCreditoMivivienda();
        return new ModalidadCreditoHipotecario();
    }

    public Cliente buscarClientePorDni(String dni) {
        for (int i = 0; i < cantClientes; i++) if (clientes[i].getDni().equalsIgnoreCase(dni)) return clientes[i];
        return null;
    }

    public String registrarCliente(Cliente c) {
        if (c.getDni().trim().isEmpty() || c.getNombres().trim().isEmpty() || c.getApellidos().trim().isEmpty()) {
            return "DNI, nombres y apellidos son obligatorios.";
        }
        if (c.getIngresoMensualFamiliar() <= 0) return "El ingreso mensual familiar debe ser mayor a cero.";
        if (("Casado".equalsIgnoreCase(c.getEstadoCivil()) || "Conviviente".equalsIgnoreCase(c.getEstadoCivil()))
                && (c.getDniConyuge().trim().isEmpty() || c.getNombreConyuge().trim().isEmpty())) {
            return "Debe ingresar DNI y nombre del cónyuge para clientes casados o convivientes.";
        }
        if (buscarClientePorDni(c.getDni()) != null) return "Ya existe un cliente con el DNI " + c.getDni() + ".";
        if (cantClientes == clientes.length) {
            Cliente[] nuevo = new Cliente[clientes.length * 2];
            for (int i = 0; i < cantClientes; i++) nuevo[i] = clientes[i];
            clientes = nuevo;
        }
        clientes[cantClientes++] = c;
        return null;
    }

    public String modificarCliente(String dniOrig, Cliente act) {
        for (int i = 0; i < cantClientes; i++) {
            if (clientes[i].getDni().equalsIgnoreCase(dniOrig)) {
                if (("Casado".equalsIgnoreCase(act.getEstadoCivil()) || "Conviviente".equalsIgnoreCase(act.getEstadoCivil()))
                        && (act.getDniConyuge().trim().isEmpty() || act.getNombreConyuge().trim().isEmpty())) {
                    return "Datos del cónyuge son obligatorios.";
                }
                clientes[i] = act;
                return null;
            }
        }
        return "Cliente no encontrado.";
    }

    public String eliminarCliente(String dni) {
        for (int i = 0; i < cantVentas; i++) {
            if (ventas[i].getCliente().getDni().equalsIgnoreCase(dni)) return "No se puede eliminar: cliente tiene ventas.";
        }
        for (int i = 0; i < cantClientes; i++) {
            if (clientes[i].getDni().equalsIgnoreCase(dni)) {
                for (int j = i; j < cantClientes - 1; j++) clientes[j] = clientes[j + 1];
                clientes[--cantClientes] = null;
                return null;
            }
        }
        return "Cliente no encontrado.";
    }

    // ==================== RF04: ADICIONALES Y PAQUETES ====================
    public String registrarAdicional(String codProy, Adicional ad) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        if (p == null) return "Proyecto no encontrado.";
        if (ad.getPrecio() <= 0 || ad.getCantidadDisponible() < 0) return "Precio y stock inválidos.";
        return p.agregarAdicional(ad) ? null : "Código de adicional duplicado en el proyecto.";
    }

    public String modificarAdicional(String codProy, String codAd, String nom, double precio, int stock) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        if (p == null) return "Proyecto no encontrado.";
        Adicional a = p.buscarAdicionalPorCodigo(codAd);
        if (a == null) return "Adicional no encontrado.";
        a.setNombre(nom); a.setPrecio(precio); a.setCantidadDisponible(stock);
        return null;
    }

    public String eliminarAdicional(String codProy, String codAd) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        return (p != null && p.eliminarAdicional(codAd)) ? null : "No se encontró el adicional.";
    }

    public PaquetePromocional buscarPaquetePorCodigo(String cod) {
        for (int i = 0; i < cantPaquetes; i++) if (paquetes[i].getCodigo().equalsIgnoreCase(cod)) return paquetes[i];
        return null;
    }

    public String registrarPaquete(PaquetePromocional pq) {
        if (pq.getPrecioPromocional() <= 0 || pq.getCantAdicionales() == 0) return "Precio promocional inválido o sin adicionales.";
        if (buscarPaquetePorCodigo(pq.getCodigo()) != null) return "Código de paquete ya existe.";
        if (cantPaquetes == paquetes.length) {
            PaquetePromocional[] nuevo = new PaquetePromocional[paquetes.length * 2];
            for (int i = 0; i < cantPaquetes; i++) nuevo[i] = paquetes[i];
            paquetes = nuevo;
        }
        paquetes[cantPaquetes++] = pq;
        return null;
    }

    public String eliminarPaquete(String cod) {
        for (int i = 0; i < cantPaquetes; i++) {
            if (paquetes[i].getCodigo().equalsIgnoreCase(cod)) {
                for (int j = i; j < cantPaquetes - 1; j++) paquetes[j] = paquetes[j + 1];
                paquetes[--cantPaquetes] = null;
                return null;
            }
        }
        return "Paquete no encontrado.";
    }

    // ==================== RF05: SEPARACIÓN Y VENTA ====================
    public String registrarVenta(Cliente cliente, AsesorInmobiliario asesor, Proyecto proyecto,
                                 UnidadInmobiliaria unidad, String[] copropietarios, int cantCoprop,
                                 Adicional[] adicSel, int cantAdicSel,
                                 PaquetePromocional[] paqSel, int cantPaqSel,
                                 double montoSeparacion, double cuotaInicialTotal,
                                 double montoDesembolsoBanco, int numCuotasDirectas,
                                 LocalDate fechaReg, Venta[] outVenta) {
        if (cliente == null || asesor == null || proyecto == null || unidad == null) return "Complete cliente, proyecto y unidad.";

        // Validación (a): Unidad disponible
        if (!UnidadInmobiliaria.ESTADO_DISPONIBLE.equals(unidad.getEstado())) {
            String msg = UnidadInmobiliaria.ESTADO_SEPARADA.equals(unidad.getEstado())
                    ? "ya fue separado por otro cliente" : "se encuentra en estado " + unidad.getEstado();
            return "El departamento " + unidad.getCodigo() + " de la " + unidad.getTorre() + " " + msg + ".";
        }
        if (numCuotasDirectas < 1 || numCuotasDirectas > 24) return "Las cuotas directas deben estar entre 1 y 24.";
        if (montoSeparacion <= 0 || cuotaInicialTotal < montoSeparacion) return "Montos de separación/inicial inválidos.";

        double precioU = unidad.calcularPrecio();
        double totAd = 0; for (int i = 0; i < cantAdicSel; i++) totAd += adicSel[i].calcularPrecio();
        double totPq = 0; for (int i = 0; i < cantPaqSel; i++) totPq += paqSel[i].calcularPrecio();
        double desc = cliente.getModalidadCompra().calcularDescuentoOBono(precioU);
        double sub = Math.max(0.0, precioU + totAd + totPq - desc);
        double totalConIGV = sub + (sub * IFacturable.PORCENTAJE_CONSTRUCCION * IFacturable.TASA_IGV);

        // Validación (b): Cuota inicial mínima según modalidad
        double pctMin = cliente.getModalidadCompra().getPorcentajeCuotaInicialMinima();
        double minIni = totalConIGV * pctMin;
        if (cuotaInicialTotal + 0.01 < minIni) {
            return String.format("Cuota inicial (S/ %,.2f) menor al mínimo de %.1f%% para %s (mínimo: S/ %,.2f).",
                    cuotaInicialTotal, pctMin * 100, cliente.getModalidadCompra().getNombre(), minIni);
        }

        if (!cliente.getModalidadCompra().requiereDesembolsoBanco()) montoDesembolsoBanco = 0.0;
        if (cuotaInicialTotal + montoDesembolsoBanco > totalConIGV + 0.01) return "Inicial + banco supera el total.";

        // Validación (c): Cuota mensual <= 30% ingreso mensual familiar
        double cuotaMensual = Math.max(0.0, totalConIGV - cuotaInicialTotal - montoDesembolsoBanco) / numCuotasDirectas;
        if (cuotaMensual > cliente.getCapacidadPagoMensual() + 0.01) {
            return String.format("La cuota mensual (S/ %,.2f) supera el 30%% del ingreso familiar (máximo S/ %,.2f).",
                    cuotaMensual, cliente.getCapacidadPagoMensual());
        }

        // Validación (d): Stock de adicionales (individuales + incluidos en paquetes)
        Adicional[] req = new Adicional[50];
        int[] cants = new int[50];
        int nReq = 0;
        for (int i = 0; i < cantAdicSel; i++) nReq = acumularReq(req, cants, nReq, adicSel[i]);
        for (int i = 0; i < cantPaqSel; i++) {
            for (int j = 0; j < paqSel[i].getCantAdicionales(); j++) {
                nReq = acumularReq(req, cants, nReq, paqSel[i].getAdicionalesIncluidos()[j]);
            }
        }
        for (int i = 0; i < nReq; i++) {
            if (req[i].getCantidadDisponible() < cants[i]) {
                return String.format("Stock insuficiente para '%s' en %s (disponible: %d, requerido: %d).",
                        req[i].getNombre(), proyecto.getNombre(), req[i].getCantidadDisponible(), cants[i]);
            }
        }
        for (int i = 0; i < nReq; i++) req[i].descontarStock(cants[i]);

        String numContrato = String.format("CTR-%d-%04d", fechaReg.getYear(), correlativoContrato++);
        Venta v = new Venta(numContrato, fechaReg, cliente, asesor, proyecto, unidad,
                copropietarios, cantCoprop, adicSel, cantAdicSel, paqSel, cantPaqSel,
                montoSeparacion, cuotaInicialTotal, montoDesembolsoBanco, numCuotasDirectas);
        unidad.setEstado(UnidadInmobiliaria.ESTADO_SEPARADA);
        v.agregarHistorial("Ninguno", Venta.ESTADO_SEPARADA, asesor.getUsuario(),
                "Separación registrada (vence " + v.getFechaVencimientoSeparacion() + ")");

        if (cantVentas == ventas.length) {
            Venta[] nuevo = new Venta[ventas.length * 2];
            for (int i = 0; i < cantVentas; i++) nuevo[i] = ventas[i];
            ventas = nuevo;
        }
        ventas[cantVentas++] = v;
        if (outVenta != null && outVenta.length > 0) outVenta[0] = v;
        return null;
    }

    private int acumularReq(Adicional[] req, int[] cants, int n, Adicional ad) {
        for (int i = 0; i < n; i++) {
            if (req[i].getCodigo().equalsIgnoreCase(ad.getCodigo())) { cants[i]++; return n; }
        }
        req[n] = ad; cants[n] = 1; return n + 1;
    }

    // ==================== RF06 & RF07: PAGOS, ESTADOS, COMPROBANTES ====================
    public Venta buscarVentaPorContrato(String ctr) {
        for (int i = 0; i < cantVentas; i++) if (ventas[i].getNumeroContrato().equalsIgnoreCase(ctr)) return ventas[i];
        return null;
    }

    private String validarComprobante(String tipo, String ruc, String razon) {
        if ("Factura".equalsIgnoreCase(tipo)) {
            if (ruc == null || !ruc.trim().matches("\\d{11}")) return "Para Factura ingrese un RUC de 11 dígitos.";
            if (razon == null || razon.trim().isEmpty()) return "Para Factura la Razón Social es obligatoria.";
        }
        return null;
    }

    private Comprobante emitirComprobante(Venta v, String tipo, String ruc, String razon,
                                          LocalDate fecha, String concepto, double cap, double mora) {
        String num = "Factura".equalsIgnoreCase(tipo)
                ? String.format("F001-%05d", correlativoFactura++)
                : String.format("B001-%05d", correlativoBoleta++);
        Comprobante c = new Comprobante(num, tipo, fecha, v.getNumeroContrato(), v.getProyecto().getCodigo(),
                concepto, v.getCliente().getDni(), v.getCliente().getNombreCompleto(), ruc, razon, cap, mora,
                v.getProporcionUnidades(), v.getProporcionAdicionales(), v.getProporcionPaquetes());
        if (cantComprobantes == comprobantes.length) {
            Comprobante[] nuevo = new Comprobante[comprobantes.length * 2];
            for (int i = 0; i < cantComprobantes; i++) nuevo[i] = comprobantes[i];
            comprobantes = nuevo;
        }
        comprobantes[cantComprobantes++] = c;
        return c;
    }

    public String registrarPagoSeparacion(Venta v, String tipo, String ruc, String razon, LocalDate fecha, Comprobante[] out) {
        if (v.esInmutable()) return "Venta inmutable (" + v.getEstado() + ").";
        if (v.isSeparacionPagada()) return "La separación ya está pagada.";
        String err = validarComprobante(tipo, ruc, razon); if (err != null) return err;
        v.setSeparacionPagada(true);
        Comprobante c = emitirComprobante(v, tipo, ruc, razon, fecha, "Pago separación " + v.getUnidad().getCodigo(), v.getMontoSeparacion(), 0);
        v.agregarHistorial(v.getEstado(), v.getEstado(), usr(), "Separación pagada. " + c.getNumeroCorrelativo());
        if (out != null && out.length > 0) out[0] = c;
        return null;
    }

    public String marcarVentaDesistida(Venta v, String motivo) {
        if (v.esInmutable()) return "La venta es inmutable (" + v.getEstado() + ").";
        if (!Venta.ESTADO_SEPARADA.equals(v.getEstado())) return "Solo se desisten ventas en estado Separada.";
        String ant = v.getEstado();
        v.setEstado(Venta.ESTADO_DESISTIDA);
        v.getUnidad().setEstado(UnidadInmobiliaria.ESTADO_DISPONIBLE);
        for (int i = 0; i < v.getCantAdicionales(); i++) v.getAdicionales()[i].devolverStock(1);
        for (int i = 0; i < v.getCantPaquetes(); i++) {
            PaquetePromocional pq = v.getPaquetes()[i];
            for (int j = 0; j < pq.getCantAdicionales(); j++) pq.getAdicionalesIncluidos()[j].devolverStock(1);
        }
        v.agregarHistorial(ant, Venta.ESTADO_DESISTIDA, usr(), motivo);
        return null;
    }

    public int verificarSeparacionesVencidas(LocalDate fechaEval) {
        int cont = 0;
        for (int i = 0; i < cantVentas; i++) {
            if (Venta.ESTADO_SEPARADA.equals(ventas[i].getEstado()) && fechaEval.isAfter(ventas[i].getFechaVencimientoSeparacion())) {
                marcarVentaDesistida(ventas[i], "Vencimiento automático >15 días al " + fechaEval);
                cont++;
            }
        }
        return cont;
    }

    public String registrarFirmaContratoYCuotaInicial(Venta v, String tipo, String ruc, String razon, LocalDate fecha, Comprobante[] out) {
        if (v.esInmutable()) return "Venta inmutable (" + v.getEstado() + ").";
        if (v.isCuotaInicialPagada()) return "El contrato ya fue firmado.";
        if (fecha.isAfter(v.getFechaVencimientoSeparacion())) {
            marcarVentaDesistida(v, "Plazo de 15 días vencido al intentar firmar el " + fecha);
            return "El plazo de 15 días venció. La venta pasó a Desistida y la unidad volvió a Disponible.";
        }
        String err = validarComprobante(tipo, ruc, razon); if (err != null) return err;
        double saldoIni = v.getSaldoCuotaInicialPorPagar();
        String ant = v.getEstado();
        v.setSeparacionPagada(true); v.setCuotaInicialPagada(true);
        v.setEstado(Venta.ESTADO_CONTRATO_FIRMADO);
        v.getUnidad().setEstado(UnidadInmobiliaria.ESTADO_VENDIDA);
        Comprobante c = emitirComprobante(v, tipo, ruc, razon, fecha, "Firma contrato y cuota inicial " + v.getUnidad().getCodigo(), saldoIni, 0);
        v.agregarHistorial(ant, Venta.ESTADO_CONTRATO_FIRMADO, usr(), "Contrato firmado. " + c.getNumeroCorrelativo());
        if (out != null && out.length > 0) out[0] = c;
        return null;
    }

    public String registrarPagoCuota(Venta v, int numCuota, String tipo, String ruc, String razon, LocalDate fecha, Comprobante[] out) {
        if (v.esInmutable()) return "Venta inmutable (" + v.getEstado() + ").";
        if (Venta.ESTADO_SEPARADA.equals(v.getEstado())) return "Primero firme el contrato y pague la cuota inicial.";
        if (numCuota < 1 || numCuota > v.getCantCuotas()) return "Número de cuota inválido.";
        Cuota q = v.getCronograma()[numCuota - 1];
        if (q.isPagada()) return "La cuota N° " + numCuota + " ya fue pagada.";
        String err = validarComprobante(tipo, ruc, razon); if (err != null) return err;

        double mora = q.calcularInteresMoratorio(fecha);
        Comprobante c = emitirComprobante(v, tipo, ruc, razon, fecha, "Pago Cuota #" + numCuota + "/" + v.getCantCuotas(), q.getMonto(), mora);
        q.marcarPagada(fecha, mora, c.getNumeroCorrelativo());
        v.sumarInteresesMoraPagados(mora);

        String ant = v.getEstado();
        if (v.contarCuotasVencidas(fecha) >= 3) v.setEstado(Venta.ESTADO_EN_MOROSIDAD);
        else if (Venta.ESTADO_EN_MOROSIDAD.equals(ant)) v.setEstado(Venta.ESTADO_CONTRATO_FIRMADO);
        v.agregarHistorial(ant, v.getEstado(), usr(), "Pago Cuota #" + numCuota + " (" + c.getNumeroCorrelativo() + ")");
        if (out != null && out.length > 0) out[0] = c;
        return null;
    }

    public String registrarDesembolsoBanco(Venta v, String tipo, String ruc, String razon, LocalDate fecha, Comprobante[] out) {
        if (v.esInmutable()) return "Venta inmutable.";
        if (Venta.ESTADO_SEPARADA.equals(v.getEstado())) return "Firme el contrato antes del desembolso bancario.";
        if (v.getMontoDesembolsoBanco() <= 0) return "Esta venta no tiene financiamiento bancario.";
        if (v.isDesembolsoBancoPagado()) return "El desembolso bancario ya fue registrado.";
        String err = validarComprobante(tipo, ruc, razon); if (err != null) return err;

        v.setDesembolsoBancoPagado(true);
        Comprobante c = emitirComprobante(v, tipo, ruc, razon, fecha, "Desembolso Bancario " + v.getCliente().getModalidadCompra().getNombre(), v.getMontoDesembolsoBanco(), 0);
        v.agregarHistorial(v.getEstado(), v.getEstado(), usr(), "Desembolso banco registrado. " + c.getNumeroCorrelativo());
        if (out != null && out.length > 0) out[0] = c;
        return null;
    }

    public int actualizarMorosidadGlobal(LocalDate fechaEval) {
        int n = 0;
        for (int i = 0; i < cantVentas; i++) {
            Venta v = ventas[i];
            if (Venta.ESTADO_CONTRATO_FIRMADO.equals(v.getEstado()) && v.contarCuotasVencidas(fechaEval) >= 3) {
                v.setEstado(Venta.ESTADO_EN_MOROSIDAD);
                v.agregarHistorial(Venta.ESTADO_CONTRATO_FIRMADO, Venta.ESTADO_EN_MOROSIDAD, usr(),
                        "Morosidad automática: " + v.contarCuotasVencidas(fechaEval) + " cuotas vencidas al " + fechaEval);
                n++;
            }
        }
        return n;
    }

    // ==================== RF06: OBRA, ENTREGA Y POSTVENTA ====================
    public String actualizarAvanceObra(String codProy, String torre, double est, double alb, double inst, double acab) {
        Proyecto p = buscarProyectoPorCodigo(codProy);
        if (p == null) return "Proyecto no encontrado.";
        TorreObra t = p.buscarTorre(torre);
        if (t == null) return "Torre no encontrada.";
        if (est < 0 || est > 100 || alb < 0 || alb > 100 || inst < 0 || inst > 100 || acab < 0 || acab > 100) {
            return "Los porcentajes deben estar entre 0 y 100.";
        }
        String dni = usuarioActual != null ? usuarioActual.getDni() : "00000000";
        String nom = usuarioActual != null ? usuarioActual.getNombreCompleto() : "Ingeniero";
        t.actualizarAvance(est, alb, inst, acab, dni, nom);
        return null;
    }

    public String entregarUnidad(Venta v) {
        if (v == null || v.esInmutable()) return "Venta inválida o inmutable.";
        if (Venta.ESTADO_SEPARADA.equals(v.getEstado())) return "Unidad aún en separación.";
        TorreObra t = v.getProyecto().buscarTorre(v.getUnidad().getTorre());
        if (t == null || !t.estaTerminada()) {
            return String.format("La %s tiene %.2f%% de avance (se requiere 100%%).", v.getUnidad().getTorre(), t != null ? t.calcularAvancePonderado() : 0.0);
        }
        if (v.getSaldoPendiente() > 0.05) {
            return String.format("La venta mantiene un saldo pendiente de S/ %,.2f.", v.getSaldoPendiente());
        }
        String ant = v.getEstado();
        v.setEstado(Venta.ESTADO_ENTREGADA);
        v.getUnidad().setEstado(UnidadInmobiliaria.ESTADO_ENTREGADA);
        v.agregarHistorial(ant, Venta.ESTADO_ENTREGADA, usr(), "Entrega oficial de unidad al cliente.");
        return null;
    }

    public String registrarObservacionPostventa(Venta v, String desc) {
        if (v == null || !Venta.ESTADO_ENTREGADA.equals(v.getEstado())) return "Solo se registran observaciones en unidades Entregadas.";
        if (desc == null || desc.trim().isEmpty()) return "Ingrese la descripción de la observación.";
        v.agregarObservacionPostventa(new ObservacionPostventa(String.format("OBS-%04d", correlativoObs++), desc.trim(),
                usuarioActual != null ? usuarioActual.getNombreCompleto() : "Ingeniero"));
        return null;
    }

    public String cerrarObservacionPostventa(Venta v, String codObs, String solucion) {
        if (v == null) return "Seleccione una venta.";
        ObservacionPostventa o = v.buscarObservacion(codObs);
        if (o == null) return "Observación no encontrada.";
        if (ObservacionPostventa.ESTADO_CERRADA.equals(o.getEstado())) return "La observación ya está cerrada.";
        if (solucion == null || solucion.trim().isEmpty()) return "Ingrese la solución aplicada.";
        o.cerrar(solucion.trim());
        return null;
    }

    // ==================== RF08: REPORTES GERENCIALES ====================
    public Object[][] generarReporteInventario() {
        int filas = 0; for (int i = 0; i < cantProyectos; i++) filas += proyectos[i].getCantTorres();
        Object[][] tab = new Object[filas + 1][8];
        int r = 0, tD = 0, tS = 0, tV = 0, tE = 0, tG = 0;
        for (int i = 0; i < cantProyectos; i++) {
            Proyecto p = proyectos[i];
            for (int t = 0; t < p.getCantTorres(); t++) {
                String nt = p.getTorres()[t].getNombreTorre();
                int d = 0, s = 0, v = 0, e = 0;
                for (int u = 0; u < p.getCantUnidades(); u++) {
                    UnidadInmobiliaria un = p.getUnidades()[u];
                    if (un.getTorre().equalsIgnoreCase(nt)) {
                        if (UnidadInmobiliaria.ESTADO_DISPONIBLE.equals(un.getEstado())) d++;
                        else if (UnidadInmobiliaria.ESTADO_SEPARADA.equals(un.getEstado())) s++;
                        else if (UnidadInmobiliaria.ESTADO_VENDIDA.equals(un.getEstado())) v++;
                        else if (UnidadInmobiliaria.ESTADO_ENTREGADA.equals(un.getEstado())) e++;
                    }
                }
                int tot = d + s + v + e;
                tab[r++] = new Object[]{ p.getNombre(), nt, d, s, v, e, tot, String.format("%.1f%%", tot > 0 ? (v + e) * 100.0 / tot : 0.0) };
                tD += d; tS += s; tV += v; tE += e; tG += tot;
            }
        }
        tab[r] = new Object[]{ "TOTAL GENERAL", "-", tD, tS, tV, tE, tG, String.format("%.1f%%", tG > 0 ? (tV + tE) * 100.0 / tG : 0.0) };
        return tab;
    }

    public Object[][] generarReporteProductividadAsesores() {
        int nA = 0; for (int i = 0; i < cantEmpleados; i++) if (empleados[i] instanceof AsesorInmobiliario) nA++;
        Object[][] tab = new Object[nA + 1][5];
        int r = 0, tSep = 0, tCer = 0; double tMon = 0;
        for (int i = 0; i < cantEmpleados; i++) {
            if (empleados[i] instanceof AsesorInmobiliario) {
                AsesorInmobiliario as = (AsesorInmobiliario) empleados[i];
                int sep = 0, cer = 0; double mon = 0;
                for (int v = 0; v < cantVentas; v++) {
                    if (ventas[v].getAsesor().getDni().equals(as.getDni())) {
                        String est = ventas[v].getEstado();
                        if (Venta.ESTADO_CONTRATO_FIRMADO.equals(est) || Venta.ESTADO_EN_MOROSIDAD.equals(est) || Venta.ESTADO_ENTREGADA.equals(est)) {
                            cer++; mon += ventas[v].getPrecioTotalConIGV();
                        } else if (Venta.ESTADO_SEPARADA.equals(est)) sep++;
                    }
                }
                tab[r++] = new Object[]{ as.getDni(), as.getNombreCompleto(), sep, cer, String.format("S/ %,.2f", mon) };
                tSep += sep; tCer += cer; tMon += mon;
            }
        }
        tab[r] = new Object[]{ "TOTAL", nA + " Asesores", tSep, tCer, String.format("S/ %,.2f", tMon) };
        return tab;
    }

    public Object[][] generarReporteProductividadIngenieros() {
        int filas = 0; for (int i = 0; i < cantProyectos; i++) filas += proyectos[i].getCantTorres();
        Object[][] tab = new Object[filas + 1][6];
        int r = 0; double sum = 0;
        for (int i = 0; i < cantProyectos; i++) {
            Proyecto p = proyectos[i];
            for (int t = 0; t < p.getCantTorres(); t++) {
                TorreObra tr = p.getTorres()[t];
                double av = tr.calcularAvancePonderado(); sum += av;
                tab[r++] = new Object[]{ tr.getNombreIngenieroResponsable(), p.getNombre(), tr.getNombreTorre(),
                        String.format("E:%.0f%% A:%.0f%% I:%.0f%% Ac:%.0f%%", tr.getPctEstructuras(), tr.getPctAlbanileria(), tr.getPctInstalaciones(), tr.getPctAcabados()),
                        String.format("%.2f%%", av), tr.getFechaUltimaActualizacion().toString() };
            }
        }
        tab[r] = new Object[]{ "PROMEDIO GENERAL", cantProyectos + " Proyectos", filas + " Torres", "-", String.format("%.2f%%", filas > 0 ? sum / filas : 0.0), "-" };
        return tab;
    }

    public Object[][] generarReporteCarteraMorosa(LocalDate ref) {
        int nM = 0; for (int i = 0; i < cantVentas; i++) if (ventas[i].contarCuotasVencidas(ref) > 0) nM++;
        Object[][] tab = new Object[nM + 1][8];
        int r = 0, tC = 0; double tCap = 0, tMor = 0;
        for (int i = 0; i < cantVentas; i++) {
            Venta v = ventas[i]; int cv = v.contarCuotasVencidas(ref);
            if (cv > 0) {
                double cap = v.calcularMontoCuotasVencidas(ref), mor = v.calcularMoraAcumuladaVencida(ref);
                tab[r++] = new Object[]{ v.getNumeroContrato(), v.getCliente().getNombreCompleto(), v.getCliente().getDni(),
                        v.getProyecto().getCodigo() + "/" + v.getUnidad().getCodigo(), cv, String.format("S/ %,.2f", cap),
                        String.format("S/ %,.2f", mor), v.calcularMaxDiasAtraso(ref) + " días (" + v.getEstado() + ")" };
                tC += cv; tCap += cap; tMor += mor;
            }
        }
        tab[r] = new Object[]{ "TOTAL MOROSOS", nM + " Clientes", "-", "-", tC, String.format("S/ %,.2f", tCap),
                String.format("S/ %,.2f", tMor), String.format("Total: S/ %,.2f", tCap + tMor) };
        return tab;
    }

    public Object[][] generarReporteIngresos(LocalDate desde, LocalDate hasta) {
        Object[][] tab = new Object[cantProyectos + 1][6];
        double tU = 0, tA = 0, tP = 0, tM = 0, tG = 0;
        for (int i = 0; i < cantProyectos; i++) {
            Proyecto p = proyectos[i];
            double u = 0, a = 0, pq = 0, m = 0;
            for (int c = 0; c < cantComprobantes; c++) {
                Comprobante comp = comprobantes[c];
                if (comp.getCodigoProyecto().equalsIgnoreCase(p.getCodigo())
                        && !comp.getFechaEmision().isBefore(desde) && !comp.getFechaEmision().isAfter(hasta)) {
                    u += comp.getIngresoUnidades(); a += comp.getIngresoAdicionales();
                    pq += comp.getIngresoPaquetes(); m += comp.getMontoInteresMora();
                }
            }
            double tot = u + a + pq + m;
            tab[i] = new Object[]{ p.getCodigo() + " - " + p.getNombre(), String.format("S/ %,.2f", u),
                    String.format("S/ %,.2f", a), String.format("S/ %,.2f", pq), String.format("S/ %,.2f", m), String.format("S/ %,.2f", tot) };
            tU += u; tA += a; tP += pq; tM += m; tG += tot;
        }
        tab[cantProyectos] = new Object[]{ "TOTAL GENERAL", String.format("S/ %,.2f", tU), String.format("S/ %,.2f", tA),
                String.format("S/ %,.2f", tP), String.format("S/ %,.2f", tM), String.format("S/ %,.2f", tG) };
        return tab;
    }

    private String usr() { return usuarioActual != null ? usuarioActual.getUsuario() : "sistema"; }

    private void cargarDatosIniciales() {
        registrarEmpleado(new Administrador("40112233", "Carlos", "Mendoza Ríos", "admin", "1234"));
        AsesorInmobiliario a1 = new AsesorInmobiliario("45223344", "Valeria", "Salazar Quispe", "asesor1", "1234");
        AsesorInmobiliario a2 = new AsesorInmobiliario("46334455", "Diego", "Paredes Luna", "asesor2", "1234");
        registrarEmpleado(a1); registrarEmpleado(a2);
        IngenieroResidente i1 = new IngenieroResidente("41998877", "Jorge", "Castillo Vega", "ing1", "1234", "CIP-184520", "PRY-SUR01");
        IngenieroResidente i2 = new IngenieroResidente("42887766", "Sofía", "Huamán Torres", "ing2", "1234", "CIP-201944", "PRY-SMI02");
        registrarEmpleado(i1); registrarEmpleado(i2);

        Proyecto p1 = new Proyecto("PRY-SUR01", "Condominio Parque del Sur", "Av. Caminos del Inca 1450", "Santiago de Surco", 2, 8, "2027-06-30");
        Proyecto p2 = new Proyecto("PRY-SMI02", "Residencial Brisas del Mar", "Av. Costanera 2210", "San Miguel", 2, 6, "2026-12-15");
        registrarProyecto(p1); registrarProyecto(p2);

        p1.buscarTorre("Torre A").actualizarAvance(100, 100, 100, 100, i1.getDni(), i1.getNombreCompleto());
        p1.buscarTorre("Torre B").actualizarAvance(100, 80, 60, 40, i1.getDni(), i1.getNombreCompleto());
        p2.buscarTorre("Torre A").actualizarAvance(100, 90, 75, 50, i2.getDni(), i2.getNombreCompleto());
        p2.buscarTorre("Torre B").actualizarAvance(70, 40, 20, 0, i2.getDni(), i2.getNombreCompleto());

        registrarUnidadEnProyecto("PRY-SUR01", new Flat("A-101", "PRY-SUR01", "Torre A", 1, 72, 6, 2, "Interior", 5800, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Flat("A-301", "PRY-SUR01", "Torre A", 3, 80, 5, 3, "Exterior", 6000, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Flat("A-501", "PRY-SUR01", "Torre A", 5, 78, 4, 2, "Exterior", 6000, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Duplex("A-701", "PRY-SUR01", "Torre A", 7, 110, 28, 3, "Exterior", 6100, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Penthouse("A-801", "PRY-SUR01", "Torre A", 8, 135, 55, 4, "Exterior", 6500, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Flat("B-402", "PRY-SUR01", "Torre B", 4, 75, 5, 2, "Exterior", 5800, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Flat("B-602", "PRY-SUR01", "Torre B", 6, 82, 6, 3, "Exterior", 5900, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SUR01", new Penthouse("B-802", "PRY-SUR01", "Torre B", 8, 130, 45, 4, "Exterior", 6400, UnidadInmobiliaria.ESTADO_DISPONIBLE));

        registrarUnidadEnProyecto("PRY-SMI02", new Flat("M-101", "PRY-SMI02", "Torre A", 1, 58, 4, 2, "Interior", 4800, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SMI02", new Flat("M-501", "PRY-SMI02", "Torre A", 5, 68, 5, 3, "Exterior", 5000, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SMI02", new Duplex("M-601", "PRY-SMI02", "Torre A", 6, 90, 22, 3, "Exterior", 5100, UnidadInmobiliaria.ESTADO_DISPONIBLE));
        registrarUnidadEnProyecto("PRY-SMI02", new Penthouse("M-602", "PRY-SMI02", "Torre B", 6, 110, 40, 3, "Exterior", 5400, UnidadInmobiliaria.ESTADO_DISPONIBLE));

        Adicional adEst1 = new Adicional("AD-EST1", "PRY-SUR01", "Estacionamiento Simple", 45000, 12);
        Adicional adDep1 = new Adicional("AD-DEP1", "PRY-SUR01", "Depósito 6 m2", 15000, 10);
        Adicional adCoc1 = new Adicional("AD-COC1", "PRY-SUR01", "Cocina Equipada", 12000, 8);
        registrarAdicional("PRY-SUR01", adEst1); registrarAdicional("PRY-SUR01", adDep1); registrarAdicional("PRY-SUR01", adCoc1);

        PaquetePromocional pq1 = new PaquetePromocional("PQ-SUR01", "PRY-SUR01", "Pack Full Hogar (Estac.+Dep.)", 52000);
        pq1.agregarAdicional(adEst1); pq1.agregarAdicional(adDep1); registrarPaquete(pq1);

        Adicional adEst2 = new Adicional("AD-EST2", "PRY-SMI02", "Estacionamiento Techado", 38000, 8);
        registrarAdicional("PRY-SMI02", adEst2);

        Cliente c1 = new Cliente("70112233", "Lucía", "Fernández Rojas", "Casado", "70112234", "Martín Gómez", "987654321", "lucia@gmail.com", 28000, new ModalidadContado());
        Cliente c2 = new Cliente("71223344", "Andrés", "Vargas Quispe", "Soltero", "", "", "998877665", "andres@gmail.com", 16000, new ModalidadCreditoHipotecario());
        Cliente c3 = new Cliente("72334455", "Mariana", "Delgado Chávez", "Conviviente", "72334456", "Pedro Silva", "945123789", "mariana@gmail.com", 11000, new ModalidadCreditoMivivienda());
        registrarCliente(c1); registrarCliente(c2); registrarCliente(c3);

        this.usuarioActual = a1;
        // Venta 1: Pagada 100% en Torre A (100% avance) -> Lista para Entrega por Ingeniero
        Venta[] v1o = new Venta[1]; LocalDate f1 = LocalDate.now().minusMonths(4);
        registrarVenta(c1, a1, p1, p1.buscarUnidadPorCodigo("A-101"), new String[]{"Martín Gómez"}, 1,
                new Adicional[]{adCoc1}, 1, new PaquetePromocional[]{pq1}, 1, 5000, 480000, 0, 2, f1, v1o);
        if (v1o[0] != null) {
            registrarPagoSeparacion(v1o[0], "Boleta", "", "", f1, null);
            registrarFirmaContratoYCuotaInicial(v1o[0], "Boleta", "", "", f1.plusDays(4), null);
            registrarPagoCuota(v1o[0], 1, "Boleta", "", "", f1.plusMonths(1), null);
            registrarPagoCuota(v1o[0], 2, "Boleta", "", "", f1.plusMonths(2), null);
        }
        // Venta 2: En Morosidad (3 cuotas vencidas) -> Visible en Cartera Morosa
        Venta[] v2o = new Venta[1]; LocalDate f2 = LocalDate.now().minusMonths(5);
        registrarVenta(c2, a2, p1, p1.buscarUnidadPorCodigo("B-402"), new String[0], 0,
                new Adicional[]{adEst1}, 1, new PaquetePromocional[0], 0, 3000, 60000, 350000, 12, f2, v2o);
        if (v2o[0] != null) {
            registrarPagoSeparacion(v2o[0], "Factura", "20556677881", "INVERSIONES VARGAS E.I.R.L.", f2, null);
            registrarFirmaContratoYCuotaInicial(v2o[0], "Factura", "20556677881", "INVERSIONES VARGAS E.I.R.L.", f2.plusDays(3), null);
            registrarPagoCuota(v2o[0], 1, "Factura", "20556677881", "INVERSIONES VARGAS E.I.R.L.", f2.plusMonths(1), null);
            actualizarMorosidadGlobal(LocalDate.now());
        }
        // Venta 3: Separada reciente (Crédito Mivivienda con BBP)
        Venta[] v3o = new Venta[1];
        registrarVenta(c3, a1, p2, p2.buscarUnidadPorCodigo("M-101"), new String[]{"Pedro Silva"}, 1,
                new Adicional[0], 0, new PaquetePromocional[0], 0, 2000, 25000, 200000, 18, LocalDate.now().minusDays(2), v3o);
        if (v3o[0] != null) registrarPagoSeparacion(v3o[0], "Boleta", "", "", LocalDate.now().minusDays(2), null);
        this.usuarioActual = null;
    }

    public Empleado[] getEmpleados() { return empleados; }
    public int getCantEmpleados() { return cantEmpleados; }
    public Proyecto[] getProyectos() { return proyectos; }
    public int getCantProyectos() { return cantProyectos; }
    public PaquetePromocional[] getPaquetes() { return paquetes; }
    public int getCantPaquetes() { return cantPaquetes; }
    public Cliente[] getClientes() { return clientes; }
    public int getCantClientes() { return cantClientes; }
    public Venta[] getVentas() { return ventas; }
    public int getCantVentas() { return cantVentas; }
    public Comprobante[] getComprobantes() { return comprobantes; }
    public int getCantComprobantes() { return cantComprobantes; }
}