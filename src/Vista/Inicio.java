package Vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Inicio {

    private static final Color AZUL_PANEL = new Color(-15774591);
    private final JPanel Main;

    public Inicio() {
        Main = new JPanel(new BorderLayout());
        Main.setBackground(new Color(-1381654));
        Main.add(crearMenuLateral(), BorderLayout.WEST);
        Main.add(new PanelBanner(RecursosVista.cargarImagen(
                        "BANNER_GYMANAGER.png")),
                BorderLayout.CENTER);
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(AZUL_PANEL);
        menu.setBorder(new EmptyBorder(20, 12, 20, 12));
        menu.setPreferredSize(new Dimension(205, 0));

        JLabel titulo = new JLabel("GYMANAGER", SwingConstants.CENTER);
        titulo.setFont(new Font("Britannic Bold", Font.ITALIC, 20));
        titulo.setForeground(new Color(-29630));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel logo = new JLabel();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setIcon(RecursosVista.cargarIcono(
                "LOGOWOLGYM.png", 150, 150));

        JButton btnInicio = crearBoton("Inicio");
        JButton btnAyuda = crearBoton("?  Ayuda");
        JButton btnRegistro = crearBoton("Registro clientes");
        JButton btnMembresias = crearBoton("Membresias");
        JButton btnAsistencias = crearBoton("Asistencias");
        JButton btnVentas = crearBoton("Ventas");
        JButton btnReportes = crearBoton("Reportes");
        JButton btnCerrarSesion = crearBoton("Cerrar sesión");

        btnInicio.setEnabled(false);
        btnAyuda.addActionListener(e -> RecursosVista.mostrarAyuda(Main));
        btnRegistro.addActionListener(e -> cambiarVentana(Registro.crearVentana()));
        btnMembresias.addActionListener(e -> cambiarVentana(Membresias.crearVentana()));
        btnAsistencias.addActionListener(e -> cambiarVentana(Asistencias.crearVentana()));
        btnVentas.addActionListener(e -> cambiarVentana(VentasProductos.crearVentana()));
        btnReportes.addActionListener(e -> cambiarVentana(Venta.crearVentana()));
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        menu.add(titulo);
        menu.add(Box.createVerticalStrut(8));
        menu.add(logo);
        menu.add(Box.createVerticalStrut(28));
        menu.add(btnInicio);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnRegistro);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnMembresias);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnAsistencias);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnVentas);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnReportes);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnAyuda);
        menu.add(Box.createVerticalGlue());
        menu.add(btnCerrarSesion);
        return menu;
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        boton.setBackground(AZUL_PANEL);
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        return boton;
    }

    private void cambiarVentana(JFrame nuevaVentana) {
        nuevaVentana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Window actual = SwingUtilities.getWindowAncestor(Main);
        if (actual != null) {
            actual.dispose();
        }
    }

    private void cerrarSesion() {
        Window actual = SwingUtilities.getWindowAncestor(Main);
        if (actual != null) {
            actual.dispose();
        }
        InicioSesion.crearVentana();
    }

    public JPanel getMain() {
        return Main;
    }

    public static JFrame crearVentana() {
        JFrame frame = new JFrame("Inicio - GYMANAGER");
        frame.setContentPane(new Inicio().getMain());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        return frame;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InicioSesion::crearVentana);
    }

    private static class PanelBanner extends JPanel {
        private final BufferedImage imagen;

        private PanelBanner(BufferedImage imagen) {
            this.imagen = imagen;
            setBackground(new Color(-1381654));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (imagen == null) {
                return;
            }

            int margen = 28;
            int anchoDisponible = Math.max(1, getWidth() - margen * 2);
            int altoDisponible = Math.max(1, getHeight() - margen * 2);
            double escala = Math.min(
                    (double) anchoDisponible / imagen.getWidth(),
                    (double) altoDisponible / imagen.getHeight()
            );
            int ancho = (int) Math.round(imagen.getWidth() * escala);
            int alto = (int) Math.round(imagen.getHeight() * escala);
            int x = (getWidth() - ancho) / 2;
            int y = (getHeight() - alto) / 2;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(imagen, x, y, ancho, alto, null);
            g2.dispose();
        }
    }
}
