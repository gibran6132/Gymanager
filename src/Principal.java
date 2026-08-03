import Vista.InicioSesion;

import javax.swing.SwingUtilities;

public class Principal {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(InicioSesion::crearVentana);
    }
}
