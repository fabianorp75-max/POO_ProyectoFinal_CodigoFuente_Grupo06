package vista;

import Gestion.SistemaInmobiliario;
import modelo.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class FrmPrincipal extends JFrame {
    private SistemaInmobiliario sistema;
    private JTabbedPane tabs;

    // Modelos de tabla principales para refresco sincronizado
    private DefaultTableModel modEmp, modProy, modUni, modCli, modAdic, modPaq, modVentas, modCuotas, modObs;
    private JComboBox<Proyecto> cboProyUni, cboProyAdic, cboProyVenta, cboProyObra, cboProyMapa;
    private JComboBox<Cliente> cboCliVenta;
    private JComboBox<UnidadInmobiliaria> cboUniVenta;
    private JComboBox<String> cboTorreObra, cboTorreMapa;
    private JPanel panelGrillaMapa;
    private JLabel lblAvanceObra;
    private JProgressBar barAvance;
    private JTextField txtEst, txtAlb, txtInst, txtAcab;
    private JComboBox<Venta> cboVentaObra;

    public FrmPrincipal(SistemaInmobiliario sistema) {
        this.sistema = sistema;
        Empleado usr = sistema.getUsuarioActual();
        setTitle("Gestión Inmobiliaria - " + usr.getNombreCompleto() + " [" + usr.getRol() + "]");
        setSize(1220, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(21, 67, 96));
        top.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel lblInfo = new JLabel("Usuario: " + usr.getNombreCompleto() + "   |   Rol: " + usr.getRol());
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> {
            sistema.cerrarSesion();
            new FrmLogin(sistema).setVisible(true);
            dispose();
        });
        top.add(lblInfo, BorderLayout.WEST);
        top.add(btnSalir, BorderLayout.EAST);

        tabs = new JTabbedPane();
        String rol = usr.getRol();

        // RF09: Restricción estricta de módulos según rol
        if ("Administrador".equals(rol)) {
            tabs.addTab("1. Personal (RF01)", crearPanelPersonal());
            tabs.addTab("2. Proyectos y Unidades (RF02)", crearPanelProyectosUnidades());
            tabs.addTab("3. Adicionales y Paquetes (RF04)", crearPanelAdicionalesPaquetes());
            tabs.addTab("4. Mapa de Torres (RF10)", crearPanelMapaTorres());
            tabs.addTab("5. Reportes Gerenciales (RF08)", crearPanelReportes());
        } else if ("Asesor Inmobiliario".equals(rol)) {
            tabs.addTab("1. Clientes (RF03)", crearPanelClientes());
            tabs.addTab("2. Nueva Separación/Venta (RF05)", crearPanelNuevaVenta());
            tabs.addTab("3. Gestión Ventas, Pagos y Facturación (RF06-RF07)", crearPanelGestionVentas());
            tabs.addTab("4. Mapa de Torres (RF10)", crearPanelMapaTorres());
            tabs.addTab("5. Reportes Gerenciales (RF08)", crearPanelReportes());
        } else if ("Ingeniero Residente".equals(rol)) {
            tabs.addTab("1. Avance de Obra, Entregas y Postventa (RF06)", crearPanelObraYPostventa());
            tabs.addTab("2. Mapa de Torres (RF10)", crearPanelMapaTorres());
        }

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refrescarTodo();
    }

    // ==================== RF01: PANEL PERSONAL ====================
    private JPanel crearPanelPersonal() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel f = new JPanel(new GridLayout(3, 6, 6, 6));
        JTextField txtDni = new JTextField(), txtNom = new JTextField(), txtApe = new JTextField();
        JTextField txtUsr = new JTextField(), txtPwd = new JTextField(), txtCip = new JTextField(), txtProy = new JTextField();
        JComboBox<String> cboRol = new JComboBox<>(new String[]{"Administrador", "Asesor Inmobiliario", "Ingeniero Residente"});

        f.add(new JLabel("DNI:")); f.add(txtDni); f.add(new JLabel("Nombres:")); f.add(txtNom); f.add(new JLabel("Apellidos:")); f.add(txtApe);
        f.add(new JLabel("Usuario:")); f.add(txtUsr); f.add(new JLabel("Contraseña:")); f.add(txtPwd); f.add(new JLabel("Rol:")); f.add(cboRol);
        f.add(new JLabel("CIP (Ing.):")); f.add(txtCip); f.add(new JLabel("Cod. Proyecto (Ing.):")); f.add(txtProy);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bReg = new JButton("Registrar"), bMod = new JButton("Modificar"), bEli = new JButton("Eliminar");
        btns.add(bReg); btns.add(bMod); btns.add(bEli);
        JPanel norte = new JPanel(new BorderLayout()); norte.add(f, BorderLayout.CENTER); norte.add(btns, BorderLayout.SOUTH);

        modEmp = new DefaultTableModel(new String[]{"DNI", "Nombre Completo", "Usuario", "Rol", "Detalle Rol"}, 0);
        JTable tbl = new JTable(modEmp);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row >= 0) {
                Empleado em = sistema.buscarEmpleadoPorDni(modEmp.getValueAt(row, 0).toString());
                if (em != null) {
                    txtDni.setText(em.getDni()); txtNom.setText(em.getNombres()); txtApe.setText(em.getApellidos());
                    txtUsr.setText(em.getUsuario()); txtPwd.setText(em.getContrasena()); cboRol.setSelectedItem(em.getRol());
                    if (em instanceof IngenieroResidente) {
                        txtCip.setText(((IngenieroResidente) em).getNumeroCIP());
                        txtProy.setText(((IngenieroResidente) em).getCodigoProyectoCargo());
                    } else { txtCip.setText(""); txtProy.setText(""); }
                }
            }
        });

        bReg.addActionListener(e -> {
            Empleado nuevo = construirEmpleado(txtDni.getText().trim(), txtNom.getText().trim(), txtApe.getText().trim(),
                    txtUsr.getText().trim(), txtPwd.getText().trim(), (String) cboRol.getSelectedItem(), txtCip.getText().trim(), txtProy.getText().trim());
            mostrarResultado(sistema.registrarEmpleado(nuevo), "Empleado registrado correctamente.");
        });
        bMod.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { alerta("Seleccione un empleado de la tabla."); return; }
            String dniOrig = modEmp.getValueAt(row, 0).toString();
            Empleado nuevo = construirEmpleado(txtDni.getText().trim(), txtNom.getText().trim(), txtApe.getText().trim(),
                    txtUsr.getText().trim(), txtPwd.getText().trim(), (String) cboRol.getSelectedItem(), txtCip.getText().trim(), txtProy.getText().trim());
            mostrarResultado(sistema.modificarEmpleado(dniOrig, nuevo), "Empleado modificado.");
        });
        bEli.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { alerta("Seleccione un empleado."); return; }
            mostrarResultado(sistema.eliminarEmpleado(modEmp.getValueAt(row, 0).toString()), "Empleado eliminado.");
        });

        p.add(norte, BorderLayout.NORTH);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private Empleado construirEmpleado(String dni, String nom, String ape, String usr, String pwd, String rol, String cip, String codProy) {
        if ("Administrador".equals(rol)) return new Administrador(dni, nom, ape, usr, pwd);
        if ("Ingeniero Residente".equals(rol)) return new IngenieroResidente(dni, nom, ape, usr, pwd, cip, codProy);
        return new AsesorInmobiliario(dni, nom, ape, usr, pwd);
    }

    // ==================== RF02: PROYECTOS Y UNIDADES ====================
    private JPanel crearPanelProyectosUnidades() {
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setDividerLocation(270);

        // Superior: Proyectos
        JPanel pProy = new JPanel(new BorderLayout(5, 5));
        pProy.setBorder(BorderFactory.createTitledBorder("Proyectos Inmobiliarios"));
        JPanel fP = new JPanel(new GridLayout(2, 8, 4, 4));
        JTextField tCod = new JTextField(), tNom = new JTextField(), tDir = new JTextField(), tDist = new JTextField();
        JTextField tTor = new JTextField("2"), tPis = new JTextField("8"), tEnt = new JTextField("2027-12-01");
        fP.add(new JLabel("Código:")); fP.add(tCod); fP.add(new JLabel("Nombre:")); fP.add(tNom);
        fP.add(new JLabel("Dirección:")); fP.add(tDir); fP.add(new JLabel("Distrito:")); fP.add(tDist);
        fP.add(new JLabel("Torres:")); fP.add(tTor); fP.add(new JLabel("Pisos:")); fP.add(tPis);
        fP.add(new JLabel("Entrega:")); fP.add(tEnt);
        JButton bRegP = new JButton("Registrar Proyecto"), bEliP = new JButton("Eliminar");
        JPanel bP = new JPanel(new FlowLayout(FlowLayout.LEFT)); bP.add(bRegP); bP.add(bEliP);

        modProy = new DefaultTableModel(new String[]{"Código", "Nombre", "Distrito", "Dirección", "Torres", "Pisos", "Entrega"}, 0);
        JTable tblP = new JTable(modProy);
        bRegP.addActionListener(e -> {
            try {
                Proyecto pr = new Proyecto(tCod.getText().trim(), tNom.getText().trim(), tDir.getText().trim(),
                        tDist.getText().trim(), Integer.parseInt(tTor.getText().trim()), Integer.parseInt(tPis.getText().trim()), tEnt.getText().trim());
                mostrarResultado(sistema.registrarProyecto(pr), "Proyecto registrado.");
            } catch (NumberFormatException ex) { alerta("Torres y pisos deben ser números enteros."); }
        });
        bEliP.addActionListener(e -> {
            int r = tblP.getSelectedRow(); if (r < 0) return;
            mostrarResultado(sistema.eliminarProyecto(modProy.getValueAt(r, 0).toString()), "Proyecto eliminado.");
        });
        JPanel np = new JPanel(new BorderLayout()); np.add(fP, BorderLayout.CENTER); np.add(bP, BorderLayout.SOUTH);
        pProy.add(np, BorderLayout.NORTH); pProy.add(new JScrollPane(tblP), BorderLayout.CENTER);

        // Inferior: Unidades
        JPanel pUni = new JPanel(new BorderLayout(5, 5));
        pUni.setBorder(BorderFactory.createTitledBorder("Unidades Inmobiliarias por Proyecto (Cálculo Polimórfico: Flat / Dúplex / Penthouse)"));
        JPanel fU = new JPanel(new GridLayout(3, 8, 4, 4));
        cboProyUni = new JComboBox<>();
        JTextField uCod = new JTextField(), uTor = new JTextField("Torre A"), uPis = new JTextField("1");
        JTextField uAT = new JTextField("75"), uAL = new JTextField("10"), uDor = new JTextField("2"), uPm2 = new JTextField("5800");
        JComboBox<String> uTipo = new JComboBox<>(new String[]{"Flat", "Dúplex", "Penthouse"});
        JComboBox<String> uVista = new JComboBox<>(new String[]{"Exterior", "Interior"});
        fU.add(new JLabel("Proyecto:")); fU.add(cboProyUni); fU.add(new JLabel("Cod. Unidad:")); fU.add(uCod);
        fU.add(new JLabel("Torre:")); fU.add(uTor); fU.add(new JLabel("Piso:")); fU.add(uPis);
        fU.add(new JLabel("Área Tech.(m2):")); fU.add(uAT); fU.add(new JLabel("Área Libre(m2):")); fU.add(uAL);
        fU.add(new JLabel("Dormitorios:")); fU.add(uDor); fU.add(new JLabel("Precio Base m2:")); fU.add(uPm2);
        fU.add(new JLabel("Tipo:")); fU.add(uTipo); fU.add(new JLabel("Vista:")); fU.add(uVista);

        JButton bRegU = new JButton("Registrar Unidad"), bEliU = new JButton("Eliminar Unidad"), bDetU = new JButton("Ver Cálculo Polimórfico");
        JPanel bU = new JPanel(new FlowLayout(FlowLayout.LEFT)); bU.add(bRegU); bU.add(bEliU); bU.add(bDetU);

        modUni = new DefaultTableModel(new String[]{"Código", "Torre", "Piso", "Tipo", "Techada", "Libre", "Vista", "Precio Calculado", "Estado"}, 0);
        JTable tblU = new JTable(modUni);
        cboProyUni.addActionListener(e -> cargarTablaUnidades());

        bRegU.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyUni.getSelectedItem();
            if (pr == null) return;
            try {
                UnidadInmobiliaria un = sistema.crearInstanciaUnidad((String) uTipo.getSelectedItem(), uCod.getText().trim(),
                        pr.getCodigo(), uTor.getText().trim(), Integer.parseInt(uPis.getText().trim()),
                        Double.parseDouble(uAT.getText().trim()), Double.parseDouble(uAL.getText().trim()),
                        Integer.parseInt(uDor.getText().trim()), (String) uVista.getSelectedItem(),
                        Double.parseDouble(uPm2.getText().trim()), UnidadInmobiliaria.ESTADO_DISPONIBLE);
                mostrarResultado(sistema.registrarUnidadEnProyecto(pr.getCodigo(), un), "Unidad registrada.");
            } catch (NumberFormatException ex) { alerta("Verifique los valores numéricos de la unidad."); }
        });
        bEliU.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyUni.getSelectedItem(); int r = tblU.getSelectedRow();
            if (pr == null || r < 0) return;
            mostrarResultado(sistema.eliminarUnidadDeProyecto(pr.getCodigo(), modUni.getValueAt(r, 0).toString()), "Unidad eliminada.");
        });
        bDetU.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyUni.getSelectedItem(); int r = tblU.getSelectedRow();
            if (pr == null || r < 0) return;
            UnidadInmobiliaria un = pr.buscarUnidadPorCodigo(modUni.getValueAt(r, 0).toString());
            if (un != null) JOptionPane.showMessageDialog(this, un.getDetalleCalculoPrecio(), "Desglose de Precio", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel nu = new JPanel(new BorderLayout()); nu.add(fU, BorderLayout.CENTER); nu.add(bU, BorderLayout.SOUTH);
        pUni.add(nu, BorderLayout.NORTH); pUni.add(new JScrollPane(tblU), BorderLayout.CENTER);

        split.setTopComponent(pProy); split.setBottomComponent(pUni);
        JPanel cont = new JPanel(new BorderLayout()); cont.add(split, BorderLayout.CENTER);
        return cont;
    }

    // ==================== RF03: CLIENTES ====================
    private JPanel crearPanelClientes() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel f = new JPanel(new GridLayout(3, 6, 5, 5));
        JTextField dni = new JTextField(), nom = new JTextField(), ape = new JTextField();
        JComboBox<String> estCiv = new JComboBox<>(new String[]{"Soltero", "Casado", "Conviviente", "Divorciado", "Viudo"});
        JTextField dniCon = new JTextField(), nomCon = new JTextField(), tel = new JTextField(), cor = new JTextField(), ing = new JTextField("12000");
        JComboBox<String> mod = new JComboBox<>(new String[]{"Contado", "Crédito Hipotecario", "Crédito Mivivienda"});

        f.add(new JLabel("DNI:")); f.add(dni); f.add(new JLabel("Nombres:")); f.add(nom); f.add(new JLabel("Apellidos:")); f.add(ape);
        f.add(new JLabel("Estado Civil:")); f.add(estCiv); f.add(new JLabel("DNI Cónyuge:")); f.add(dniCon); f.add(new JLabel("Nombre Cónyuge:")); f.add(nomCon);
        f.add(new JLabel("Teléfono:")); f.add(tel); f.add(new JLabel("Ingreso Mensual:")); f.add(ing); f.add(new JLabel("Modalidad:")); f.add(mod);

        JButton bReg = new JButton("Registrar Cliente"), bMod = new JButton("Modificar"), bEli = new JButton("Eliminar");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(new JLabel("Correo:")); cor.setColumns(16); btns.add(cor); btns.add(bReg); btns.add(bMod); btns.add(bEli);

        modCli = new DefaultTableModel(new String[]{"DNI", "Nombre Completo", "Est. Civil", "Cónyuge", "Ingreso Mensual", "Tope Cuota 30%", "Modalidad"}, 0);
        JTable tbl = new JTable(modCli);
        tbl.getSelectionModel().addListSelectionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r >= 0) {
                Cliente c = sistema.buscarClientePorDni(modCli.getValueAt(r, 0).toString());
                if (c != null) {
                    dni.setText(c.getDni()); nom.setText(c.getNombres()); ape.setText(c.getApellidos());
                    estCiv.setSelectedItem(c.getEstadoCivil()); dniCon.setText(c.getDniConyuge()); nomCon.setText(c.getNombreConyuge());
                    tel.setText(c.getTelefono()); cor.setText(c.getCorreo()); ing.setText(String.valueOf(c.getIngresoMensualFamiliar()));
                    mod.setSelectedItem(c.getModalidadCompra().getNombre());
                }
            }
        });
        bReg.addActionListener(e -> {
            try {
                Cliente c = new Cliente(dni.getText().trim(), nom.getText().trim(), ape.getText().trim(), (String) estCiv.getSelectedItem(),
                        dniCon.getText().trim(), nomCon.getText().trim(), tel.getText().trim(), cor.getText().trim(),
                        Double.parseDouble(ing.getText().trim()), sistema.crearModalidad((String) mod.getSelectedItem()));
                mostrarResultado(sistema.registrarCliente(c), "Cliente registrado.");
            } catch (NumberFormatException ex) { alerta("Ingreso mensual debe ser numérico."); }
        });
        bMod.addActionListener(e -> {
            int r = tbl.getSelectedRow(); if (r < 0) return;
            try {
                Cliente c = new Cliente(dni.getText().trim(), nom.getText().trim(), ape.getText().trim(), (String) estCiv.getSelectedItem(),
                        dniCon.getText().trim(), nomCon.getText().trim(), tel.getText().trim(), cor.getText().trim(),
                        Double.parseDouble(ing.getText().trim()), sistema.crearModalidad((String) mod.getSelectedItem()));
                mostrarResultado(sistema.modificarCliente(modCli.getValueAt(r, 0).toString(), c), "Cliente modificado.");
            } catch (NumberFormatException ex) { alerta("Ingreso inválido."); }
        });
        bEli.addActionListener(e -> {
            int r = tbl.getSelectedRow(); if (r < 0) return;
            mostrarResultado(sistema.eliminarCliente(modCli.getValueAt(r, 0).toString()), "Cliente eliminado.");
        });

        JPanel n = new JPanel(new BorderLayout()); n.add(f, BorderLayout.CENTER); n.add(btns, BorderLayout.SOUTH);
        p.add(n, BorderLayout.NORTH); p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    // ==================== RF04: ADICIONALES Y PAQUETES ====================
    private JPanel crearPanelAdicionalesPaquetes() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(580);

        JPanel pA = new JPanel(new BorderLayout(5, 5));
        pA.setBorder(BorderFactory.createTitledBorder("Adicionales por Proyecto"));
        cboProyAdic = new JComboBox<>();
        JTextField aCod = new JTextField(), aNom = new JTextField(), aPre = new JTextField("15000"), aStk = new JTextField("10");
        JPanel fA = new JPanel(new GridLayout(3, 4, 4, 4));
        fA.add(new JLabel("Proyecto:")); fA.add(cboProyAdic); fA.add(new JLabel("Código:")); fA.add(aCod);
        fA.add(new JLabel("Nombre:")); fA.add(aNom); fA.add(new JLabel("Precio S/:")); fA.add(aPre);
        fA.add(new JLabel("Stock:")); fA.add(aStk);
        JButton bRegA = new JButton("Registrar"), bEliA = new JButton("Eliminar");
        fA.add(bRegA); fA.add(bEliA);
        modAdic = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Stock"}, 0);
        JTable tblA = new JTable(modAdic);
        cboProyAdic.addActionListener(e -> cargarTablaAdicionales());
        bRegA.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyAdic.getSelectedItem(); if (pr == null) return;
            try {
                mostrarResultado(sistema.registrarAdicional(pr.getCodigo(),
                        new Adicional(aCod.getText().trim(), pr.getCodigo(), aNom.getText().trim(), Double.parseDouble(aPre.getText().trim()), Integer.parseInt(aStk.getText().trim()))),
                        "Adicional registrado.");
            } catch (NumberFormatException ex) { alerta("Precio o stock inválido."); }
        });
        bEliA.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyAdic.getSelectedItem(); int r = tblA.getSelectedRow();
            if (pr == null || r < 0) return;
            mostrarResultado(sistema.eliminarAdicional(pr.getCodigo(), modAdic.getValueAt(r, 0).toString()), "Adicional eliminado.");
        });
        pA.add(fA, BorderLayout.NORTH); pA.add(new JScrollPane(tblA), BorderLayout.CENTER);

        JPanel pQ = new JPanel(new BorderLayout(5, 5));
        pQ.setBorder(BorderFactory.createTitledBorder("Paquetes Promocionales (Precio Cerrado)"));
        JTextField qCod = new JTextField(), qNom = new JTextField(), qPre = new JTextField("45000");
        JPanel fQ = new JPanel(new GridLayout(2, 4, 4, 4));
        fQ.add(new JLabel("Cod. Paquete:")); fQ.add(qCod); fQ.add(new JLabel("Nombre:")); fQ.add(qNom);
        fQ.add(new JLabel("Precio Promo:")); fQ.add(qPre);
        JButton bRegQ = new JButton("Crear con filas selec."), bEliQ = new JButton("Eliminar");
        fQ.add(bRegQ); fQ.add(bEliQ);
        modPaq = new DefaultTableModel(new String[]{"Código", "Proyecto", "Nombre", "Adicionales", "Regular", "Precio Promo"}, 0);
        JTable tblQ = new JTable(modPaq);
        bRegQ.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyAdic.getSelectedItem();
            int[] rows = tblA.getSelectedRows();
            if (pr == null || rows.length == 0) { alerta("Seleccione al menos un adicional de la tabla izquierda."); return; }
            try {
                PaquetePromocional pq = new PaquetePromocional(qCod.getText().trim(), pr.getCodigo(), qNom.getText().trim(), Double.parseDouble(qPre.getText().trim()));
                for (int r : rows) {
                    Adicional ad = pr.buscarAdicionalPorCodigo(modAdic.getValueAt(r, 0).toString());
                    if (ad != null) pq.agregarAdicional(ad);
                }
                mostrarResultado(sistema.registrarPaquete(pq), "Paquete promocional registrado.");
            } catch (NumberFormatException ex) { alerta("Precio promocional inválido."); }
        });
        bEliQ.addActionListener(e -> {
            int r = tblQ.getSelectedRow(); if (r < 0) return;
            mostrarResultado(sistema.eliminarPaquete(modPaq.getValueAt(r, 0).toString()), "Paquete eliminado.");
        });
        pQ.add(fQ, BorderLayout.NORTH); pQ.add(new JScrollPane(tblQ), BorderLayout.CENTER);

        split.setLeftComponent(pA); split.setRightComponent(pQ);
        JPanel cont = new JPanel(new BorderLayout()); cont.add(split, BorderLayout.CENTER);
        return cont;
    }

    // ==================== RF05: NUEVA SEPARACIÓN / VENTA ====================
    private JPanel crearPanelNuevaVenta() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cboCliVenta = new JComboBox<>();
        cboProyVenta = new JComboBox<>();
        cboUniVenta = new JComboBox<>();
        JTextField txtCoprop = new JTextField(), txtSep = new JTextField("3000"), txtIni = new JTextField("80000");
        JTextField txtBanco = new JTextField("250000"), txtCuotas = new JTextField("12");
        DefaultListModel<Adicional> modListAd = new DefaultListModel<>();
        JList<Adicional> lstAd = new JList<>(modListAd);
        DefaultListModel<PaquetePromocional> modListPq = new DefaultListModel<>();
        JList<PaquetePromocional> lstPq = new JList<>(modListPq);
        JTextArea txtSim = new JTextArea(12, 40); txtSim.setEditable(false); txtSim.setFont(new Font("Monospaced", Font.PLAIN, 12));

        cboProyVenta.addActionListener(e -> {
            cboUniVenta.removeAllItems(); modListAd.clear(); modListPq.clear();
            Proyecto pr = (Proyecto) cboProyVenta.getSelectedItem();
            if (pr == null) return;
            for (int i = 0; i < pr.getCantUnidades(); i++) cboUniVenta.addItem(pr.getUnidades()[i]);
            for (int i = 0; i < pr.getCantAdicionales(); i++) modListAd.addElement(pr.getAdicionales()[i]);
            for (int i = 0; i < sistema.getCantPaquetes(); i++) {
                if (sistema.getPaquetes()[i].getCodigoProyecto().equals(pr.getCodigo())) modListPq.addElement(sistema.getPaquetes()[i]);
            }
        });

        JPanel form = new JPanel(new GridLayout(4, 4, 6, 6));
        form.add(new JLabel("Cliente:")); form.add(cboCliVenta);
        form.add(new JLabel("Proyecto:")); form.add(cboProyVenta);
        form.add(new JLabel("Unidad Inmobiliaria:")); form.add(cboUniVenta);
        form.add(new JLabel("Copropietarios (comas):")); form.add(txtCoprop);
        form.add(new JLabel("Separación (S/):")); form.add(txtSep);
        form.add(new JLabel("Cuota Inicial Total (S/):")); form.add(txtIni);
        form.add(new JLabel("Financ. Banco (S/, si crédito):")); form.add(txtBanco);
        form.add(new JLabel("Cuotas Directas (1-24):")); form.add(txtCuotas);

        JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
        JScrollPane s1 = new JScrollPane(lstAd); s1.setBorder(BorderFactory.createTitledBorder("Adicionales (Ctrl+clic)"));
        JScrollPane s2 = new JScrollPane(lstPq); s2.setBorder(BorderFactory.createTitledBorder("Paquetes Promo (Ctrl+clic)"));
        listas.add(s1); listas.add(s2);

        JButton bSim = new JButton("Simular Cotización"), bRegV = new JButton("Registrar Separación y Generar Cronograma");
        bRegV.setBackground(new Color(46, 125, 50)); bRegV.setForeground(Color.WHITE);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT)); btns.add(bSim); btns.add(bRegV);

        bSim.addActionListener(e -> {
            Cliente cl = (Cliente) cboCliVenta.getSelectedItem();
            UnidadInmobiliaria un = (UnidadInmobiliaria) cboUniVenta.getSelectedItem();
            if (cl == null || un == null) return;
            double pU = un.calcularPrecio(), desc = cl.getModalidadCompra().calcularDescuentoOBono(pU);
            double ad = 0; for (int i : lstAd.getSelectedIndices()) ad += modListAd.get(i).calcularPrecio();
            double pq = 0; for (int i : lstPq.getSelectedIndices()) pq += modListPq.get(i).calcularPrecio();
            double sub = Math.max(0, pU + ad + pq - desc);
            double igv = sub * 0.50 * 0.18, tot = sub + igv;
            txtSim.setText(un.getDetalleCalculoPrecio() + "\n" + cl.getModalidadCompra().getDetalleCondiciones(pU) + "\n"
                    + String.format("Adicionales: S/ %,.2f | Paquetes: S/ %,.2f | Desc/Bono: S/ %,.2f\n", ad, pq, desc)
                    + String.format("Subtotal sin IGV: S/ %,.2f | IGV (18%% sobre 50%% constr.): S/ %,.2f\n", sub, igv)
                    + String.format("PRECIO TOTAL: S/ %,.2f | Inicial Mínima (%.1f%%): S/ %,.2f | Tope Cuota 30%%: S/ %,.2f",
                    tot, cl.getModalidadCompra().getPorcentajeCuotaInicialMinima() * 100,
                    tot * cl.getModalidadCompra().getPorcentajeCuotaInicialMinima(), cl.getCapacidadPagoMensual()));
        });

        bRegV.addActionListener(e -> {
            try {
                Cliente cl = (Cliente) cboCliVenta.getSelectedItem();
                Proyecto pr = (Proyecto) cboProyVenta.getSelectedItem();
                UnidadInmobiliaria un = (UnidadInmobiliaria) cboUniVenta.getSelectedItem();
                AsesorInmobiliario as = (AsesorInmobiliario) sistema.getUsuarioActual();

                String[] cop = txtCoprop.getText().trim().isEmpty() ? new String[0] : txtCoprop.getText().trim().split(",");
                int[] iAd = lstAd.getSelectedIndices();
                Adicional[] adSel = new Adicional[iAd.length];
                for (int i = 0; i < iAd.length; i++) adSel[i] = modListAd.get(iAd[i]);
                int[] iPq = lstPq.getSelectedIndices();
                PaquetePromocional[] pqSel = new PaquetePromocional[iPq.length];
                for (int i = 0; i < iPq.length; i++) pqSel[i] = modListPq.get(iPq[i]);

                Venta[] creada = new Venta[1];
                String err = sistema.registrarVenta(cl, as, pr, un, cop, cop.length, adSel, adSel.length, pqSel, pqSel.length,
                        Double.parseDouble(txtSep.getText().trim()), Double.parseDouble(txtIni.getText().trim()),
                        Double.parseDouble(txtBanco.getText().trim()), Integer.parseInt(txtCuotas.getText().trim()),
                        LocalDate.now(), creada);
                if (err != null) { alerta(err); }
                else {
                    txtSim.setText(creada[0].generarEstadoCuentaTexto(LocalDate.now()));
                    refrescarTodo();
                    JOptionPane.showMessageDialog(this, "Venta registrada con Contrato: " + creada[0].getNumeroContrato());
                }
            } catch (NumberFormatException ex) { alerta("Verifique los montos y número de cuotas."); }
        });

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(listas, BorderLayout.NORTH);
        centro.add(new JScrollPane(txtSim), BorderLayout.CENTER);
        p.add(form, BorderLayout.NORTH); p.add(centro, BorderLayout.CENTER); p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    // ==================== RF06 & RF07: GESTIÓN DE VENTAS, PAGOS Y FACTURACIÓN ====================
    private JPanel crearPanelGestionVentas() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modVentas = new DefaultTableModel(new String[]{"Contrato", "Cliente", "Proyecto/Unidad", "Modalidad", "Total S/", "Pagado S/", "Saldo S/", "Estado"}, 0);
        JTable tblV = new JTable(modVentas);
        modCuotas = new DefaultTableModel(new String[]{"Cuota #", "Vencimiento", "Monto S/", "Estado", "Fecha Pago", "Mora S/", "Comprobante"}, 0);
        JTable tblC = new JTable(modCuotas);

        tblV.getSelectionModel().addListSelectionListener(e -> {
            int r = tblV.getSelectedRow();
            if (r >= 0) cargarCuotasDeVenta(sistema.buscarVentaPorContrato(modVentas.getValueAt(r, 0).toString()));
        });

        JComboBox<String> cboComp = new JComboBox<>(new String[]{"Boleta", "Factura"});
        JTextField txtRuc = new JTextField(11), txtRazon = new JTextField(16), txtFechaOp = new JTextField(LocalDate.now().toString(), 9);
        JPanel barraComp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraComp.add(new JLabel("Comprobante:")); barraComp.add(cboComp);
        barraComp.add(new JLabel("RUC (Factura):")); barraComp.add(txtRuc);
        barraComp.add(new JLabel("Razón Social:")); barraComp.add(txtRazon);
        barraComp.add(new JLabel("Fecha Op.(AAAA-MM-DD):")); barraComp.add(txtFechaOp);

        JButton bSep = new JButton("1. Pagar Separación"), bFirma = new JButton("2. Firmar Contrato (Inicial)"),
                bCuota = new JButton("3. Pagar Cuota Selec."), bBanco = new JButton("4. Desembolso Banco"),
                bDesist = new JButton("Desistir / Vencidas"), bEstCta = new JButton("Estado de Cuenta"), bHist = new JButton("Historial"),
                bMora = new JButton("Evaluar Morosidad");
        JPanel barraAcc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraAcc.add(bSep); barraAcc.add(bFirma); barraAcc.add(bCuota); barraAcc.add(bBanco);
        barraAcc.add(bDesist); barraAcc.add(bEstCta); barraAcc.add(bHist); barraAcc.add(bMora);

        bSep.addActionListener(e -> ejecutarPago(tblV, 1, tblC, cboComp, txtRuc, txtRazon, txtFechaOp));
        bFirma.addActionListener(e -> ejecutarPago(tblV, 2, tblC, cboComp, txtRuc, txtRazon, txtFechaOp));
        bCuota.addActionListener(e -> ejecutarPago(tblV, 3, tblC, cboComp, txtRuc, txtRazon, txtFechaOp));
        bBanco.addActionListener(e -> ejecutarPago(tblV, 4, tblC, cboComp, txtRuc, txtRazon, txtFechaOp));
        bDesist.addActionListener(e -> {
            int r = tblV.getSelectedRow();
            try {
                LocalDate fOp = LocalDate.parse(txtFechaOp.getText().trim());
                int auto = sistema.verificarSeparacionesVencidas(fOp);
                if (r >= 0) {
                    Venta v = sistema.buscarVentaPorContrato(modVentas.getValueAt(r, 0).toString());
                    if (v != null && Venta.ESTADO_SEPARADA.equals(v.getEstado())) {
                        String err = sistema.marcarVentaDesistida(v, "Desistimiento manual del cliente");
                        if (err != null) alerta(err);
                    }
                }
                refrescarTodo();
                JOptionPane.showMessageDialog(this, "Operación completada. Separaciones vencidas automáticamente: " + auto);
            } catch (Exception ex) { alerta("Fecha inválida (use AAAA-MM-DD)."); }
        });
        bEstCta.addActionListener(e -> {
            int r = tblV.getSelectedRow(); if (r < 0) return;
            Venta v = sistema.buscarVentaPorContrato(modVentas.getValueAt(r, 0).toString());
            if (v != null) mostrarTextoModal("Estado de Cuenta - " + v.getNumeroContrato(), v.generarEstadoCuentaTexto(LocalDate.now()));
        });
        bHist.addActionListener(e -> {
            int r = tblV.getSelectedRow(); if (r < 0) return;
            Venta v = sistema.buscarVentaPorContrato(modVentas.getValueAt(r, 0).toString());
            if (v == null) return;
            StringBuilder sb = new StringBuilder("HISTORIAL DE ESTADOS - " + v.getNumeroContrato() + "\n\n");
            for (int i = 0; i < v.getCantHistorial(); i++) {
                HistorialEstado h = v.getHistorial()[i];
                sb.append(String.format("[%s] %s -> %s | Usuario: %s | %s\n", h.getFechaHora(), h.getEstadoAnterior(), h.getEstadoNuevo(), h.getUsuarioResponsable(), h.getObservacion()));
            }
            mostrarTextoModal("Historial de Cambios", sb.toString());
        });
        bMora.addActionListener(e -> {
            try {
                int n = sistema.actualizarMorosidadGlobal(LocalDate.parse(txtFechaOp.getText().trim()));
                refrescarTodo();
                JOptionPane.showMessageDialog(this, "Evaluación ejecutada. Ventas pasadas a Morosidad: " + n);
            } catch (Exception ex) { alerta("Fecha inválida."); }
        });

        JPanel norte = new JPanel(new GridLayout(2, 1)); norte.add(barraComp); norte.add(barraAcc);
        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tblV), new JScrollPane(tblC));
        sp.setDividerLocation(260);
        p.add(norte, BorderLayout.NORTH); p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private void ejecutarPago(JTable tblV, int tipoOp, JTable tblC, JComboBox<String> cboComp, JTextField txtRuc, JTextField txtRazon, JTextField txtFecha) {
        int r = tblV.getSelectedRow();
        if (r < 0) { alerta("Seleccione una venta primero."); return; }
        Venta v = sistema.buscarVentaPorContrato(modVentas.getValueAt(r, 0).toString());
        try {
            LocalDate f = LocalDate.parse(txtFecha.getText().trim());
            String tc = (String) cboComp.getSelectedItem(), ruc = txtRuc.getText().trim(), raz = txtRazon.getText().trim();
            Comprobante[] compOut = new Comprobante[1];
            String err;
            if (tipoOp == 1) err = sistema.registrarPagoSeparacion(v, tc, ruc, raz, f, compOut);
            else if (tipoOp == 2) err = sistema.registrarFirmaContratoYCuotaInicial(v, tc, ruc, raz, f, compOut);
            else if (tipoOp == 3) {
                int rc = tblC.getSelectedRow();
                if (rc < 0) { alerta("Seleccione una cuota del cronograma inferior."); return; }
                err = sistema.registrarPagoCuota(v, Integer.parseInt(modCuotas.getValueAt(rc, 0).toString()), tc, ruc, raz, f, compOut);
            } else err = sistema.registrarDesembolsoBanco(v, tc, ruc, raz, f, compOut);

            if (err != null) alerta(err);
            else {
                refrescarTodo();
                cargarCuotasDeVenta(v);
                if (compOut[0] != null) mostrarTextoModal("Comprobante Emitido", compOut[0].generarTextoComprobante());
            }
        } catch (Exception ex) { alerta("Formato de fecha inválido (use AAAA-MM-DD)."); }
    }

    // ==================== RF06: AVANCE DE OBRA, ENTREGAS Y POSTVENTA (INGENIERO) ====================
    private JPanel crearPanelObraYPostventa() {
        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        sp.setDividerLocation(260);

        JPanel pObra = new JPanel(new BorderLayout(6, 6));
        pObra.setBorder(BorderFactory.createTitledBorder("Avance de Obra por Torre (Estructuras 35% | Albañilería 25% | Instalaciones 20% | Acabados 20%)"));
        cboProyObra = new JComboBox<>(); cboTorreObra = new JComboBox<>();
        txtEst = new JTextField("0", 5); txtAlb = new JTextField("0", 5); txtInst = new JTextField("0", 5); txtAcab = new JTextField("0", 5);
        barAvance = new JProgressBar(0, 100); barAvance.setStringPainted(true);
        lblAvanceObra = new JLabel("Avance Ponderado: 0.00%");

        JPanel f = new JPanel(new GridLayout(2, 6, 5, 5));
        f.add(new JLabel("Proyecto:")); f.add(cboProyObra); f.add(new JLabel("Torre:")); f.add(cboTorreObra);
        f.add(new JLabel("Estructuras %:")); f.add(txtEst); f.add(new JLabel("Albañilería %:")); f.add(txtAlb);
        f.add(new JLabel("Instalaciones %:")); f.add(txtInst); f.add(new JLabel("Acabados %:")); f.add(txtAcab);
        JButton bAct = new JButton("Actualizar Avance de Obra");
        cboProyObra.addActionListener(e -> {
            cboTorreObra.removeAllItems();
            Proyecto pr = (Proyecto) cboProyObra.getSelectedItem();
            if (pr != null) for (String t : pr.getNombresTorres()) cboTorreObra.addItem(t);
            cargarDatosTorreObra();
        });
        cboTorreObra.addActionListener(e -> cargarDatosTorreObra());
        bAct.addActionListener(e -> {
            Proyecto pr = (Proyecto) cboProyObra.getSelectedItem();
            String tor = (String) cboTorreObra.getSelectedItem();
            if (pr == null || tor == null) return;
            try {
                mostrarResultado(sistema.actualizarAvanceObra(pr.getCodigo(), tor,
                        Double.parseDouble(txtEst.getText().trim()), Double.parseDouble(txtAlb.getText().trim()),
                        Double.parseDouble(txtInst.getText().trim()), Double.parseDouble(txtAcab.getText().trim())), "Avance de obra actualizado.");
                cargarDatosTorreObra();
            } catch (NumberFormatException ex) { alerta("Ingrese valores numéricos entre 0 y 100."); }
        });
        JPanel surO = new JPanel(new FlowLayout(FlowLayout.LEFT)); surO.add(bAct); surO.add(lblAvanceObra); surO.add(barAvance);
        pObra.add(f, BorderLayout.CENTER); pObra.add(surO, BorderLayout.SOUTH);

        JPanel pPost = new JPanel(new BorderLayout(6, 6));
        pPost.setBorder(BorderFactory.createTitledBorder("Entrega de Unidades (100% Obra + Saldo S/ 0) y Garantía Postventa"));
        cboVentaObra = new JComboBox<>();
        JButton bEnt = new JButton("Entregar Unidad"), bRegObs = new JButton("Registrar Observación"), bCerObs = new JButton("Cerrar Observación");
        JPanel topP = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topP.add(new JLabel("Contrato:")); topP.add(cboVentaObra); topP.add(bEnt); topP.add(bRegObs); topP.add(bCerObs);
        modObs = new DefaultTableModel(new String[]{"Código", "Fecha", "Descripción", "Estado", "Ingeniero", "Cierre", "Solución"}, 0);
        JTable tblO = new JTable(modObs);

        cboVentaObra.addActionListener(e -> cargarObservacionesVenta());
        bEnt.addActionListener(e -> mostrarResultado(sistema.entregarUnidad((Venta) cboVentaObra.getSelectedItem()), "Unidad entregada exitosamente."));
        bRegObs.addActionListener(e -> {
            Venta v = (Venta) cboVentaObra.getSelectedItem();
            String d = JOptionPane.showInputDialog(this, "Descripción de la observación de garantía:");
            if (d != null) { mostrarResultado(sistema.registrarObservacionPostventa(v, d), "Observación registrada."); cargarObservacionesVenta(); }
        });
        bCerObs.addActionListener(e -> {
            Venta v = (Venta) cboVentaObra.getSelectedItem(); int r = tblO.getSelectedRow();
            if (v == null || r < 0) { alerta("Seleccione una observación."); return; }
            String sol = JOptionPane.showInputDialog(this, "Solución aplicada:");
            if (sol != null) { mostrarResultado(sistema.cerrarObservacionPostventa(v, modObs.getValueAt(r, 0).toString(), sol), "Observación cerrada."); cargarObservacionesVenta(); }
        });
        pPost.add(topP, BorderLayout.NORTH); pPost.add(new JScrollPane(tblO), BorderLayout.CENTER);

        sp.setTopComponent(pObra); sp.setBottomComponent(pPost);
        JPanel cont = new JPanel(new BorderLayout()); cont.add(sp, BorderLayout.CENTER);
        return cont;
    }

    // ==================== RF10: MAPA VISUAL POR TORRE Y PISO CON COLORES ====================
    private JPanel crearPanelMapaTorres() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cboProyMapa = new JComboBox<>(); cboTorreMapa = new JComboBox<>();
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Proyecto:")); top.add(cboProyMapa);
        top.add(new JLabel("Torre:")); top.add(cboTorreMapa);
        top.add(crearLeyenda("Disponible", new Color(46, 125, 50)));
        top.add(crearLeyenda("Separada", new Color(249, 168, 37)));
        top.add(crearLeyenda("Vendida", new Color(198, 40, 40)));
        top.add(crearLeyenda("Entregada", new Color(21, 101, 192)));

        panelGrillaMapa = new JPanel();
        panelGrillaMapa.setLayout(new BoxLayout(panelGrillaMapa, BoxLayout.Y_AXIS));

        cboProyMapa.addActionListener(e -> {
            cboTorreMapa.removeAllItems();
            Proyecto pr = (Proyecto) cboProyMapa.getSelectedItem();
            if (pr != null) for (String t : pr.getNombresTorres()) cboTorreMapa.addItem(t);
            dibujarMapaTorres();
        });
        cboTorreMapa.addActionListener(e -> dibujarMapaTorres());

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(panelGrillaMapa), BorderLayout.CENTER);
        return p;
    }

    private JLabel crearLeyenda(String txt, Color col) {
        JLabel l = new JLabel("  " + txt + "  ");
        l.setOpaque(true); l.setBackground(col); l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        return l;
    }

    private void dibujarMapaTorres() {
        if (panelGrillaMapa == null) return;
        panelGrillaMapa.removeAll();
        Proyecto pr = (Proyecto) cboProyMapa.getSelectedItem();
        String tor = (String) cboTorreMapa.getSelectedItem();
        if (pr == null || tor == null) { panelGrillaMapa.revalidate(); panelGrillaMapa.repaint(); return; }

        for (int piso = pr.getCantidadPisos(); piso >= 1; piso--) {
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
            JLabel lblPiso = new JLabel("PISO " + piso + ":");
            lblPiso.setPreferredSize(new Dimension(70, 30));
            lblPiso.setFont(new Font("SansSerif", Font.BOLD, 12));
            fila.add(lblPiso);

            boolean hay = false;
            for (int i = 0; i < pr.getCantUnidades(); i++) {
                UnidadInmobiliaria u = pr.getUnidades()[i];
                if (u.getTorre().equalsIgnoreCase(tor) && u.getPiso() == piso) {
                    hay = true;
                    JButton btn = new JButton(String.format("<html><center><b>%s</b> (%s)<br>%.0fm2 | S/ %,.0f</center></html>",
                            u.getCodigo(), u.getTipo(), u.getAreaTotal(), u.calcularPrecio()));
                    btn.setPreferredSize(new Dimension(170, 52));
                    btn.setForeground(Color.WHITE);
                    if (UnidadInmobiliaria.ESTADO_DISPONIBLE.equals(u.getEstado())) btn.setBackground(new Color(46, 125, 50));
                    else if (UnidadInmobiliaria.ESTADO_SEPARADA.equals(u.getEstado())) btn.setBackground(new Color(249, 168, 37));
                    else if (UnidadInmobiliaria.ESTADO_VENDIDA.equals(u.getEstado())) btn.setBackground(new Color(198, 40, 40));
                    else btn.setBackground(new Color(21, 101, 192));

                    btn.addActionListener(ev -> JOptionPane.showMessageDialog(this,
                            "Unidad: " + u.getCodigo() + " (" + u.getTorre() + ", Piso " + u.getPiso() + ")\n"
                            + "Estado: " + u.getEstado() + " | Dormitorios: " + u.getDormitorios() + " | Vista: " + u.getVista() + "\n"
                            + u.getDetalleCalculoPrecio(), "Detalle de Unidad", JOptionPane.INFORMATION_MESSAGE));
                    fila.add(btn);
                }
            }
            if (!hay) fila.add(new JLabel("(Sin unidades registradas en este piso)"));
            panelGrillaMapa.add(fila);
        }
        panelGrillaMapa.revalidate();
        panelGrillaMapa.repaint();
    }

    // ==================== RF08: REPORTES GERENCIALES ====================
    private JPanel crearPanelReportes() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JTabbedPane repTabs = new JTabbedPane();

        DefaultTableModel mInv = new DefaultTableModel(new String[]{"Proyecto", "Torre", "Disponibles", "Separadas", "Vendidas", "Entregadas", "Total", "% Vendido"}, 0);
        DefaultTableModel mAse = new DefaultTableModel(new String[]{"DNI", "Asesor", "Separadas", "Ventas Cerradas", "Monto Vendido"}, 0);
        DefaultTableModel mIng = new DefaultTableModel(new String[]{"Ingeniero", "Proyecto", "Torre", "Partidas", "Avance Ponderado", "Actualizado"}, 0);
        DefaultTableModel mMor = new DefaultTableModel(new String[]{"Contrato", "Cliente", "DNI", "Proy/Unidad", "Cuotas Venc.", "Adeudado", "Mora", "Atraso / Estado"}, 0);
        DefaultTableModel mIgr = new DefaultTableModel(new String[]{"Proyecto", "Unidades", "Adicionales", "Paquetes", "Intereses Mora", "Total Ingresos"}, 0);

        JTextField txtDesde = new JTextField(LocalDate.now().minusYears(1).toString(), 9);
        JTextField txtHasta = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
        JButton bAct = new JButton("Actualizar Reportes");

        Runnable cargarReportes = () -> {
            llenarTabla(mInv, sistema.generarReporteInventario());
            llenarTabla(mAse, sistema.generarReporteProductividadAsesores());
            llenarTabla(mIng, sistema.generarReporteProductividadIngenieros());
            llenarTabla(mMor, sistema.generarReporteCarteraMorosa(LocalDate.now()));
            try {
                llenarTabla(mIgr, sistema.generarReporteIngresos(LocalDate.parse(txtDesde.getText().trim()), LocalDate.parse(txtHasta.getText().trim())));
            } catch (Exception ex) { alerta("Rango de fechas inválido (AAAA-MM-DD)."); }
        };
        bAct.addActionListener(e -> cargarReportes.run());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ingresos Desde:")); top.add(txtDesde);
        top.add(new JLabel("Hasta:")); top.add(txtHasta); top.add(bAct);

        JSplitPane spProd = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(new JTable(mAse)), new JScrollPane(new JTable(mIng)));
        spProd.setDividerLocation(240);

        repTabs.addTab("1. Inventario por Torre", new JScrollPane(new JTable(mInv)));
        repTabs.addTab("2. Productividad Personal", spProd);
        repTabs.addTab("3. Cartera Morosa", new JScrollPane(new JTable(mMor)));
        repTabs.addTab("4. Ingresos por Fechas", new JScrollPane(new JTable(mIgr)));

        p.add(top, BorderLayout.NORTH);
        p.add(repTabs, BorderLayout.CENTER);
        cargarReportes.run();
        return p;
    }

    // ==================== MÉTODOS AUXILIARES DE REFRESCO ====================
    private void refrescarTodo() {
        if (modEmp != null) {
            modEmp.setRowCount(0);
            for (int i = 0; i < sistema.getCantEmpleados(); i++) {
                Empleado e = sistema.getEmpleados()[i];
                modEmp.addRow(new Object[]{e.getDni(), e.getNombreCompleto(), e.getUsuario(), e.getRol(), e.getDetalleRol()});
            }
        }
        if (modProy != null) {
            modProy.setRowCount(0);
            for (int i = 0; i < sistema.getCantProyectos(); i++) {
                Proyecto p = sistema.getProyectos()[i];
                modProy.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getDistrito(), p.getDireccion(), p.getCantidadTorres(), p.getCantidadPisos(), p.getFechaEstimadaEntrega()});
            }
        }
        recargarComboProyectos(cboProyUni); recargarComboProyectos(cboProyAdic);
        recargarComboProyectos(cboProyVenta); recargarComboProyectos(cboProyObra); recargarComboProyectos(cboProyMapa);

        if (modCli != null) {
            modCli.setRowCount(0);
            for (int i = 0; i < sistema.getCantClientes(); i++) {
                Cliente c = sistema.getClientes()[i];
                modCli.addRow(new Object[]{c.getDni(), c.getNombreCompleto(), c.getEstadoCivil(), c.getNombreConyuge(),
                        String.format("S/ %,.2f", c.getIngresoMensualFamiliar()), String.format("S/ %,.2f", c.getCapacidadPagoMensual()), c.getModalidadCompra().getNombre()});
            }
        }
        if (cboCliVenta != null) {
            cboCliVenta.removeAllItems();
            for (int i = 0; i < sistema.getCantClientes(); i++) cboCliVenta.addItem(sistema.getClientes()[i]);
        }
        if (modPaq != null) {
            modPaq.setRowCount(0);
            for (int i = 0; i < sistema.getCantPaquetes(); i++) {
                PaquetePromocional q = sistema.getPaquetes()[i];
                modPaq.addRow(new Object[]{q.getCodigo(), q.getCodigoProyecto(), q.getNombre(), q.getResumenAdicionales(),
                        String.format("S/ %,.2f", q.calcularPrecioRegularSinPromo()), String.format("S/ %,.2f", q.calcularPrecio())});
            }
        }
        if (modVentas != null) {
            modVentas.setRowCount(0);
            for (int i = 0; i < sistema.getCantVentas(); i++) {
                Venta v = sistema.getVentas()[i];
                modVentas.addRow(new Object[]{v.getNumeroContrato(), v.getCliente().getNombreCompleto(),
                        v.getProyecto().getCodigo() + " / " + v.getUnidad().getCodigo(), v.getCliente().getModalidadCompra().getNombre(),
                        String.format("%,.2f", v.getPrecioTotalConIGV()), String.format("%,.2f", v.getTotalCapitalPagado()),
                        String.format("%,.2f", v.getSaldoPendiente()), v.getEstado()});
            }
        }
        if (cboVentaObra != null) {
            cboVentaObra.removeAllItems();
            for (int i = 0; i < sistema.getCantVentas(); i++) cboVentaObra.addItem(sistema.getVentas()[i]);
        }
        cargarTablaUnidades();
        cargarTablaAdicionales();
        dibujarMapaTorres();
    }

    private void recargarComboProyectos(JComboBox<Proyecto> cbo) {
        if (cbo == null) return;
        Proyecto sel = (Proyecto) cbo.getSelectedItem();
        cbo.removeAllItems();
        for (int i = 0; i < sistema.getCantProyectos(); i++) cbo.addItem(sistema.getProyectos()[i]);
        if (sel != null) cbo.setSelectedItem(sel);
    }

    private void cargarTablaUnidades() {
        if (modUni == null || cboProyUni == null) return;
        modUni.setRowCount(0);
        Proyecto p = (Proyecto) cboProyUni.getSelectedItem();
        if (p == null) return;
        for (int i = 0; i < p.getCantUnidades(); i++) {
            UnidadInmobiliaria u = p.getUnidades()[i];
            modUni.addRow(new Object[]{u.getCodigo(), u.getTorre(), u.getPiso(), u.getTipo(), u.getAreaTechada(),
                    u.getAreaLibre(), u.getVista(), String.format("S/ %,.2f", u.calcularPrecio()), u.getEstado()});
        }
    }

    private void cargarTablaAdicionales() {
        if (modAdic == null || cboProyAdic == null) return;
        modAdic.setRowCount(0);
        Proyecto p = (Proyecto) cboProyAdic.getSelectedItem();
        if (p == null) return;
        for (int i = 0; i < p.getCantAdicionales(); i++) {
            Adicional a = p.getAdicionales()[i];
            modAdic.addRow(new Object[]{a.getCodigo(), a.getNombre(), String.format("S/ %,.2f", a.getPrecio()), a.getCantidadDisponible()});
        }
    }

    private void cargarCuotasDeVenta(Venta v) {
        if (modCuotas == null) return;
        modCuotas.setRowCount(0);
        if (v == null) return;
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < v.getCantCuotas(); i++) {
            Cuota q = v.getCronograma()[i];
            String est = q.isPagada() ? "Pagada" : (q.estaVencida(hoy) ? "VENCIDA (" + q.calcularDiasAtraso(hoy) + "d)" : "Pendiente");
            double mora = q.isPagada() ? q.getInteresMoratorioPagado() : q.calcularInteresMoratorio(hoy);
            modCuotas.addRow(new Object[]{q.getNumeroCuota(), q.getFechaVencimiento(), String.format("%,.2f", q.getMonto()),
                    est, q.getFechaPago() != null ? q.getFechaPago() : "-", String.format("%,.2f", mora), q.getNumeroComprobante()});
        }
    }

    private void cargarDatosTorreObra() {
        if (cboProyObra == null || cboTorreObra == null) return;
        Proyecto p = (Proyecto) cboProyObra.getSelectedItem();
        String nt = (String) cboTorreObra.getSelectedItem();
        if (p == null || nt == null) return;
        TorreObra t = p.buscarTorre(nt);
        if (t == null) return;
        txtEst.setText(String.valueOf(t.getPctEstructuras()));
        txtAlb.setText(String.valueOf(t.getPctAlbanileria()));
        txtInst.setText(String.valueOf(t.getPctInstalaciones()));
        txtAcab.setText(String.valueOf(t.getPctAcabados()));
        double av = t.calcularAvancePonderado();
        lblAvanceObra.setText(String.format("Avance Ponderado: %.2f%%", av));
        barAvance.setValue((int) Math.round(av));
    }

    private void cargarObservacionesVenta() {
        if (modObs == null || cboVentaObra == null) return;
        modObs.setRowCount(0);
        Venta v = (Venta) cboVentaObra.getSelectedItem();
        if (v == null) return;
        for (int i = 0; i < v.getCantObservaciones(); i++) {
            ObservacionPostventa o = v.getObservacionesPostventa()[i];
            modObs.addRow(new Object[]{o.getCodigo(), o.getFechaRegistro(), o.getDescripcion(), o.getEstado(),
                    o.getIngenieroRegistro(), o.getFechaCierre() != null ? o.getFechaCierre() : "-", o.getSolucion()});
        }
    }

    private void llenarTabla(DefaultTableModel m, Object[][] datos) {
        m.setRowCount(0);
        for (int i = 0; i < datos.length; i++) m.addRow(datos[i]);
    }

    private void mostrarResultado(String err, String ok) {
        if (err != null) alerta(err);
        else { refrescarTodo(); JOptionPane.showMessageDialog(this, ok, "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE); }
    }

    private void alerta(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validación del Sistema", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarTextoModal(String titulo, String contenido) {
        JTextArea area = new JTextArea(contenido, 22, 65);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
    }
}