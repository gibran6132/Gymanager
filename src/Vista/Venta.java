package Vista;

import Controlador.CrudIngresos;
import Controlador.ReporteVentasPdf;
import Modelo.PojoIngreso;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Venta {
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
    private JButton btnDia;
    private JButton btnMes;
    private JButton btnDescargarReporte;
    private JLabel lblTotal;
    private JTable tblVentas;

    private void createUIComponents() {
        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Tipo de ingreso");
        modelo.addColumn("Descripcion");
        modelo.addColumn("Fecha");
        modelo.addColumn("Importe");

        tblVentas = new JTable(modelo);
        EstiloTabla.aplicar(tblVentas);
    }

    public Venta() {
        cargarLogo();
        aplicarColorBotones();
        cargarVentasDia();

        btnDia.addActionListener(e -> {cargarVentasDia();});
        btnMes.addActionListener(e -> {cargarVentasMes();});
        btnDescargarReporte.addActionListener(e -> {descargarReporteMensual();});
        btnNavInicio.addActionListener(e -> {abrirInicio();});
        btnAyuda.addActionListener(e -> RecursosVista.mostrarAyuda(Main));
        btnNavRegistro.addActionListener(e -> {abrirRegistro();});
        btnNavMembresias.addActionListener(e -> {abrirMembresias();});
        btnNavAsistencias.addActionListener(e -> {abrirAsistencias();});
        btnNavVentas.addActionListener(e -> {abrirVentasProductos();});
        btnNavReportes.addActionListener(e -> {cargarVentasMes();});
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
                btnDia,
                btnMes,
                btnDescargarReporte,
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

    private void cargarVentasDia() {
        lblTitle.setText("Ingresos del dia");
        CrudIngresos cv = new CrudIngresos();
        cargarTabla(cv.listarDia());
    }

    private void abrirInicio() {
        JFrame frame = Inicio.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    private void cargarVentasMes() {
        lblTitle.setText("Ingresos del mes");
        CrudIngresos cv = new CrudIngresos();
        cargarTabla(cv.listarMes());
    }

    private void descargarReporteMensual() {
        CrudIngresos cv = new CrudIngresos();
        List<PojoIngreso> ventas = cv.listarMes();

        if (!cv.getUltimoError().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    Main,
                    "No se pudieron consultar los ingresos:\n" + cv.getUltimoError(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        cargarTabla(ventas);
        lblTitle.setText("Ingresos del mes");

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte mensual");
        selector.setFileFilter(new FileNameExtensionFilter(
                "Documento PDF (*.pdf)", "pdf"));
        String periodo = YearMonth.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM"));
        selector.setSelectedFile(new File(
                "reporte_ingresos_" + periodo + ".pdf"));

        if (selector.showSaveDialog(Main) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File destino = agregarExtensionPdf(selector.getSelectedFile());
        if (destino.exists()) {
            int respuesta = JOptionPane.showConfirmDialog(
                    Main,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar descarga",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            ReporteVentasPdf.generar(destino, ventas, YearMonth.now());
            JOptionPane.showMessageDialog(
                    Main,
                    "Reporte PDF guardado correctamente:\n" +
                            destino.getAbsolutePath()
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    Main,
                    "No se pudo generar el reporte:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private File agregarExtensionPdf(File archivo) {
        if (archivo.getName().toLowerCase().endsWith(".pdf")) {
            return archivo;
        }
        return new File(archivo.getParentFile(), archivo.getName() + ".pdf");
    }

    private void cargarTabla(List<PojoIngreso> ventas) {
        DefaultTableModel modelo =
                (DefaultTableModel) tblVentas.getModel();

        modelo.setRowCount(0);

        BigDecimal total = BigDecimal.ZERO;

        for (PojoIngreso venta : ventas) {
            total = total.add(venta.getImporte());

            modelo.addRow(new Object[]{
                    venta.getId(),
                    venta.getTipo(),
                    venta.getDescripcion(),
                    venta.getFecha(),
                    venta.getImporte()
            });
        }

        lblTotal.setText("Total de ingresos: $" +
                total.setScale(2, java.math.RoundingMode.HALF_UP));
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

    private void abrirAsistencias() {
        JFrame frame = Asistencias.crearVentana();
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
        JFrame frame = new JFrame("Reportes e ingresos");
        frame.setContentPane(new Venta().Main);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        return frame;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InicioSesion::crearVentana);
    }
}
