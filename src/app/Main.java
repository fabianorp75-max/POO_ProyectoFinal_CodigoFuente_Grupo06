package app;

import Gestion.SistemaInmobiliario;
import vista.FrmLogin;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            SistemaInmobiliario sistema = new SistemaInmobiliario();
            new FrmLogin(sistema).setVisible(true);
        });
    }
}

wasa