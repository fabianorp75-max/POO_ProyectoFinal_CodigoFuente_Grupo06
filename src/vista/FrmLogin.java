package vista;

import Gestion.SistemaInmobiliario;
import modelo.Empleado;
import javax.swing.*;
import java.awt.*;

public class FrmLogin extends JFrame {
    private SistemaInmobiliario sistema;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;

    public FrmLogin(SistemaInmobiliario sistema) {
        this.sistema = sistema;
        setTitle("Sistema Inmobiliario - Inicio de Sesión");
        setSize(430, 310);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        root.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("CONSTRUCTORA DE CONDOMINIOS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTitulo.setForeground(new Color(21, 67, 96));
        root.add(lblTitulo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 1, 6, 6));
        form.setBackground(Color.WHITE);
        txtUsuario = new JTextField("admin");
        txtPassword = new JPasswordField("1234");
        form.add(new JLabel("Usuario:"));
        form.add(txtUsuario);
        form.add(new JLabel("Contraseña:"));
        form.add(txtPassword);
        root.add(form, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(5, 8));
        sur.setBackground(Color.WHITE);
        JButton btnIngresar = new JButton("Ingresar al Sistema");
        btnIngresar.setBackground(new Color(21, 67, 96));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnIngresar.addActionListener(e -> iniciarSesion());

        JLabel lblAyuda = new JLabel("<html><center><small>Usuarios demo (clave 1234): <b>admin</b> | <b>asesor1</b> | <b>ing1</b></small></center></html>", SwingConstants.CENTER);
        lblAyuda.setForeground(Color.GRAY);

        sur.add(btnIngresar, BorderLayout.NORTH);
        sur.add(lblAyuda, BorderLayout.SOUTH);
        root.add(sur, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void iniciarSesion() {
        String u = txtUsuario.getText().trim();
        String p = new String(txtPassword.getPassword());
        Empleado emp = sistema.autenticar(u, p);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas. Acceso denegado.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
            return;
        }
        FrmPrincipal principal = new FrmPrincipal(sistema);
        principal.setVisible(true);
        dispose();
    }
}