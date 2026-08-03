package Vista;

import Controlador.CrudClienteMembresia;
import Modelo.PojoClienteMembresia;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Asistencias {
    private JPanel Main;
    private JLabel lblGym;
    private JLabel lblLogo;
    private JButton btnNavRegistro;
    private JButton btnNavMembresias;
    private JButton btnNavAsistencias;
    private JButton btnNavReportes;
    private JButton btnNavVentas;
    private JButton btnNavInicio;
    private JButton btnAyuda;
    private JLabel lblTitle;
    private JTextField txtBusqueda;
    private JButton btnBuscar;
    private JButton btnLimpiar;
    private JTable tblAsistencias;

    private void createUIComponents() {
        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("ID Cliente");
        modelo.addColumn("Cliente");
        modelo.addColumn("Membresia");
        modelo.addColumn("Duracion dias");
        modelo.addColumn("Fecha inicio");
        modelo.addColumn("Fecha fin");
        modelo.addColumn("Dias restantes");
        modelo.addColumn("Estado");

        tblAsistencias = new JTable(modelo);
        EstiloTabla.aplicar(tblAsistencias);
    }

    public Asistencias() {
        cargarLogo();
        aplicarColorBotones();
        cargarAsistencias("");

        btnBuscar.addActionListener(e -> {cargarAsistencias(txtBusqueda.getText().trim());});
        btnLimpiar.addActionListener(e -> {
            txtBusqueda.setText("");
            cargarAsistencias("");
        });
        btnNavInicio.addActionListener(e -> {abrirInicio();});
        btnAyuda.addActionListener(e -> RecursosVista.mostrarAyuda(Main));
        btnNavRegistro.addActionListener(e -> {abrirRegistro();});
        btnNavMembresias.addActionListener(e -> {abrirMembresias();});
        btnNavAsistencias.addActionListener(e -> {cargarAsistencias(txtBusqueda.getText().trim());});
        btnNavVentas.addActionListener(e -> {abrirVentasProductos();});
        btnNavReportes.addActionListener(e -> {abrirVenta();});
    }

    public JPanel getMain() {
        return Main;
    }

    private void cargarLogo() {
        lblLogo.setIcon(RecursosVista.cargarIcono(
                "LOGOWOLGYM.png", 150, 150));
    }

    private void aplicarColorBotones() {
        Color azulPanel = new Color(-15774591);
        JButton[] botones = {
                btnBuscar,
                btnLimpiar,
                btnNavInicio,
                btnAyuda,
                btnNavRegistro,
                btnNavMembresias,
                btnNavAsistencias,
                btnNavVentas,
                btnNavReportes
        };

        for (JButton boton : botones) {
            boton.setBackground(azulPanel);
            boton.setForeground(Color.WHITE);
            boton.setOpaque(true);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
        }
    }

    private void cargarAsistencias(String filtro) {
        DefaultTableModel modelo =
                (DefaultTableModel) tblAsistencias.getModel();

        modelo.setRowCount(0);

        CrudClienteMembresia cv = new CrudClienteMembresia();

        for (PojoClienteMembresia asistencia : cv.consultar(filtro)) {
            modelo.addRow(new Object[]{
                    asistencia.getIdCliente(),
                    asistencia.getCliente(),
                    asistencia.getMembresia(),
                    asistencia.getDuracionDias(),
                    asistencia.getFechaInicio(),
                    asistencia.getFechaFin(),
                    calcularDiasRestantes(asistencia.getFechaFin()),
                    obtenerEstado(asistencia.getFechaFin())
            });
        }
    }

    private void abrirInicio() {
        JFrame frame = Inicio.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    private long calcularDiasRestantes(Date fechaFin) {
        LocalDate hoy = LocalDate.now();
        LocalDate vencimiento = fechaFin.toLocalDate();
        long diasRestantes = ChronoUnit.DAYS.between(hoy, vencimiento);

        if (diasRestantes < 0) {
            return 0;
        }
        return diasRestantes;
    }

    private String obtenerEstado(Date fechaFin) {
        if (fechaFin.toLocalDate().isBefore(LocalDate.now())) {
            return "Vencida";
        }
        return "Activa";
    }

    private void abrirRegistro() {
        JFrame frame = Registro.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        cerrarVentanaActual();
    }

    private void abrirMembresias() {
        JFrame frame = Membresias.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        cerrarVentanaActual();
    }

    private void abrirVenta() {
        JFrame frame = Venta.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        cerrarVentanaActual();
    }

    private void abrirVentasProductos() {
        JFrame frame = VentasProductos.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        cerrarVentanaActual();
    }

    private void cerrarVentanaActual() {
        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    public static JFrame crearVentana() {
        JFrame frame = new JFrame("Asistencias");
        frame.setContentPane(new Asistencias().Main);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        return frame;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InicioSesion::crearVentana);
    }
}
