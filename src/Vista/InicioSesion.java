package Vista;

import Controlador.CrudUsuario;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.regex.Pattern;

public class InicioSesion {

    private static final Color AZUL = new Color(-15774591);
    private static final Color FONDO = new Color(-1381654);
    private static final Pattern CORREO_VALIDO =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private JPanel Main;
    private JPanel pnlContenido;
    private JPanel pnlAcceso;
    private JPanel pnlRegistro;
    private JLabel lblLogo;
    private JTextField txtNombreAcceso;
    private JPasswordField txtContrasenaAcceso;
    private JButton btnIngresar;
    private JButton btnMostrarRegistro;
    private JTextField txtNombreRegistro;
    private JTextField txtApellidoRegistro;
    private JTextField txtCorreoRegistro;
    private JPasswordField txtContrasenaRegistro;
    private JButton btnCrearCuenta;
    private JButton btnVolverAcceso;

    private final CrudUsuario crud = new CrudUsuario();
    private final JFrame ventana;

    public InicioSesion() {
        ventana = new JFrame("Acceso - GYMANAGER");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setMinimumSize(new Dimension(850, 560));
        ventana.setSize(980, 620);
        ventana.setLocationRelativeTo(null);
        ventana.setContentPane(Main);

        cargarLogo();
        aplicarEstilos();
        configurarEventos();
        mostrarTarjeta("acceso");
    }

    private void cargarLogo() {
        lblLogo.setIcon(RecursosVista.cargarIcono(
                "LOGOWOLGYM.png", 230, 230));
    }

    private void aplicarEstilos() {
        JButton[] principales = {btnIngresar, btnCrearCuenta};
        for (JButton boton : principales) {
            boton.setBackground(AZUL);
            boton.setForeground(Color.WHITE);
            boton.setOpaque(true);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
        }

        JButton[] enlaces = {btnMostrarRegistro, btnVolverAcceso};
        for (JButton boton : enlaces) {
            boton.setForeground(AZUL);
            boton.setBackground(FONDO);
            boton.setContentAreaFilled(false);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
        }
    }

    private void configurarEventos() {
        btnMostrarRegistro.addActionListener(e -> mostrarTarjeta("registro"));
        btnVolverAcceso.addActionListener(e -> mostrarTarjeta("acceso"));
        btnIngresar.addActionListener(e -> autenticar());
        txtContrasenaAcceso.addActionListener(e -> autenticar());
        btnCrearCuenta.addActionListener(e -> registrar());
    }

    private void mostrarTarjeta(String nombre) {
        CardLayout tarjetas = (CardLayout) pnlContenido.getLayout();
        tarjetas.show(pnlContenido, nombre);

        if ("acceso".equals(nombre)) {
            txtNombreAcceso.requestFocusInWindow();
        } else {
            txtNombreRegistro.requestFocusInWindow();
        }
    }

    private void autenticar() {
        String nombre = txtNombreAcceso.getText().trim();
        char[] contrasena = txtContrasenaAcceso.getPassword();
        try {
            if (nombre.isEmpty() || contrasena.length == 0) {
                mostrarAviso("Escribe tu nombre y contraseña");
                return;
            }

            if (crud.iniciarSesion(nombre, contrasena)) {
                ventana.dispose();
                Inicio.crearVentana();
            } else {
                mostrarAviso(crud.getUltimoError());
                txtContrasenaAcceso.setText("");
                txtContrasenaAcceso.requestFocusInWindow();
            }
        } finally {
            Arrays.fill(contrasena, '\0');
        }
    }

    private void registrar() {
        String nombre = txtNombreRegistro.getText().trim();
        String apellido = txtApellidoRegistro.getText().trim();
        String correo = txtCorreoRegistro.getText().trim();
        char[] contrasena = txtContrasenaRegistro.getPassword();
        try {
            if (nombre.isEmpty() || apellido.isEmpty() ||
                    correo.isEmpty() || contrasena.length == 0) {
                mostrarAviso("Completa todos los campos");
                return;
            }
            if (!CORREO_VALIDO.matcher(correo).matches()) {
                mostrarAviso("Escribe un correo válido");
                return;
            }
            if (contrasena.length < 6) {
                mostrarAviso("La contraseña debe tener al menos 6 caracteres");
                return;
            }

            if (crud.registrar(nombre, apellido, correo, contrasena)) {
                JOptionPane.showMessageDialog(
                        ventana,
                        "Cuenta creada correctamente. Ya puedes iniciar sesión.",
                        "Registro exitoso",
                        JOptionPane.INFORMATION_MESSAGE
                );
                limpiarRegistro();
                txtNombreAcceso.setText(nombre);
                mostrarTarjeta("acceso");
            } else {
                mostrarAviso(crud.getUltimoError());
            }
        } finally {
            Arrays.fill(contrasena, '\0');
        }
    }

    private void limpiarRegistro() {
        txtNombreRegistro.setText("");
        txtApellidoRegistro.setText("");
        txtCorreoRegistro.setText("");
        txtContrasenaRegistro.setText("");
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
                ventana, mensaje, "GYMANAGER", JOptionPane.WARNING_MESSAGE);
    }

    public JPanel getMain() {
        return Main;
    }

    public void mostrar() {
        ventana.setVisible(true);
    }

    public static void crearVentana() {
        new InicioSesion().mostrar();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InicioSesion::crearVentana);
    }
}
