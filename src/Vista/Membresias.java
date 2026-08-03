package Vista;

import Controlador.CrudClienteMembresia;
import Controlador.CrudMembresia;
import Controlador.CrudRegistro;
import Modelo.PojoCliente;
import Modelo.PojoClienteMembresia;
import Modelo.PojoMembresia;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Membresias {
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
    private JComboBox<ClienteItem> cmbCliente;
    private JComboBox cmbMembresiaPago;
    private JTextField txtDuracionDias;
    private JTextField txtPrecio;
    private JButton btnRegistrar;
    private JButton btnModificar;
    private JButton btnEliminarAsignacion;
    private JTable tblMembresias;
    private List<PojoClienteMembresia> asignacionesMostradas = new ArrayList<>();

    private void createUIComponents() {
        DefaultTableModel modelo = new DefaultTableModel();

        modelo.addColumn("ID");
        modelo.addColumn("Cliente");
        modelo.addColumn("Membresia");
        modelo.addColumn("Duracion dias");
        modelo.addColumn("Precio");
        modelo.addColumn("Fecha inicio");
        modelo.addColumn("Fecha fin");
        modelo.addColumn("Dias restantes");
        modelo.addColumn("Estado");

        tblMembresias = new JTable(modelo);
        EstiloTabla.aplicar(tblMembresias);
    }

    public Membresias() {
        cargarLogo();
        aplicarColorBotones();
        txtDuracionDias.setEditable(false);
        txtDuracionDias.setFocusable(false);
        cargarClientesCombo();
        cargarDatosMembresiaSeleccionada();
        cargarAsignaciones();

        btnRegistrar.addActionListener(e -> {registrarAsignacion();});
        btnModificar.addActionListener(e -> {modificarAsignacion();});
        btnEliminarAsignacion.addActionListener(e -> {eliminarAsignacion();});
        btnNavInicio.addActionListener(e -> {abrirInicio();});
        btnAyuda.addActionListener(e -> RecursosVista.mostrarAyuda(Main));
        btnNavRegistro.addActionListener(e -> {abrirRegistro();});
        btnNavMembresias.addActionListener(e -> {cargarAsignaciones();});
        btnNavAsistencias.addActionListener(e -> {abrirAsistencias();});
        btnNavVentas.addActionListener(e -> {abrirVentasProductos();});
        btnNavReportes.addActionListener(e -> {abrirVenta();});

        cmbMembresiaPago.addActionListener(e -> {cargarDatosMembresiaSeleccionada();});
        tblMembresias.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarAsignacionSeleccionada();
            }
        });
    }

    private void cargarLogo() {
        lblLogo.setIcon(RecursosVista.cargarIcono(
                "LOGOWOLGYM.png", 150, 150));
    }

    public JPanel getMain() {
        return Main;
    }

    private void aplicarColorBotones() {
        Color azulPanel = new Color(-15774591);
        JButton[] botones = {
                btnRegistrar,
                btnModificar,
                btnEliminarAsignacion,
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

    private void cargarClientesCombo() {
        cmbCliente.removeAllItems();

        CrudRegistro cv = new CrudRegistro();

        for (PojoCliente cliente : cv.listar()) {
            cmbCliente.addItem(new ClienteItem(
                    cliente.getId(),
                    cliente.getNombre() + " " + cliente.getApellido()
            ));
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

    private void cargarDatosMembresiaSeleccionada() {
        Object item = cmbMembresiaPago.getSelectedItem();

        if (item != null) {
            txtDuracionDias.setText(String.valueOf(obtenerDuracionPorNombre(item.toString())));
        }
    }

    private int obtenerDuracionPorNombre(String nombre) {
        if (nombre.startsWith("D")) {
            return 1;
        }
        if (nombre.startsWith("M")) {
            return 30;
        }
        if (nombre.startsWith("A")) {
            return 365;
        }
        return 0;
    }

    private void cargarAsignaciones() {
        DefaultTableModel modelo =
                (DefaultTableModel) tblMembresias.getModel();

        modelo.setRowCount(0);

        CrudClienteMembresia cv = new CrudClienteMembresia();
        asignacionesMostradas = cv.listar();

        for (PojoClienteMembresia asignacion : asignacionesMostradas) {
            modelo.addRow(new Object[]{
                    asignacion.getIdClienteMembresia(),
                    asignacion.getCliente(),
                    asignacion.getMembresia(),
                    asignacion.getDuracionDias(),
                    asignacion.getPrecio(),
                    asignacion.getFechaInicio(),
                    asignacion.getFechaFin(),
                    calcularDiasRestantes(asignacion.getFechaFin()),
                    obtenerEstado(asignacion.getFechaFin())
            });
        }
    }

    private void cargarAsignacionSeleccionada() {
        int filaVista = tblMembresias.getSelectedRow();
        if (filaVista < 0) {
            return;
        }

        int filaModelo = tblMembresias.convertRowIndexToModel(filaVista);
        if (filaModelo >= asignacionesMostradas.size()) {
            return;
        }

        PojoClienteMembresia asignacion =
                asignacionesMostradas.get(filaModelo);
        seleccionarCliente(asignacion.getIdCliente());
        seleccionarMembresia(asignacion.getMembresia());
        txtDuracionDias.setText(
                String.valueOf(asignacion.getDuracionDias()));
        txtPrecio.setText(asignacion.getPrecio().toPlainString());
    }

    private void seleccionarCliente(int idCliente) {
        for (int i = 0; i < cmbCliente.getItemCount(); i++) {
            ClienteItem item = cmbCliente.getItemAt(i);
            if (item.id == idCliente) {
                cmbCliente.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarMembresia(String nombre) {
        for (int i = 0; i < cmbMembresiaPago.getItemCount(); i++) {
            Object item = cmbMembresiaPago.getItemAt(i);
            if (item != null && nombre.equals(item.toString())) {
                cmbMembresiaPago.setSelectedIndex(i);
                return;
            }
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

    private PojoClienteMembresia obtenerAsignacionFormulario(
            int idClienteMembresia, Date fechaInicio) {
        Object clienteItem = cmbCliente.getSelectedItem();
        Object membresiaItem = cmbMembresiaPago.getSelectedItem();
        String duracionDias = txtDuracionDias.getText().trim();
        String precio = txtPrecio.getText().trim();

        if (!(clienteItem instanceof ClienteItem) || membresiaItem == null) {
            JOptionPane.showMessageDialog(null,
                    "Debe seleccionar un cliente y una membresia",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!duracionDias.matches("\\d+")) {
            JOptionPane.showMessageDialog(null,
                    "La duracion solo debe contener numeros",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!precio.matches("\\d+(\\.\\d{1,2})?")) {
            JOptionPane.showMessageDialog(null,
                    "El precio debe ser numerico. Ejemplo: 350 o 350.50",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }

        ClienteItem cliente = (ClienteItem) clienteItem;
        String nombreMembresia = membresiaItem.toString();
        int dias = Integer.parseInt(duracionDias);
        BigDecimal precioMembresia = new BigDecimal(precio);
        PojoMembresia membresia = new CrudMembresia().buscarOCrearPorNombre(
                nombreMembresia,
                dias,
                precioMembresia
        );

        if (membresia == null) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo obtener o crear la membresia seleccionada",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (fechaInicio == null) {
            fechaInicio = new Date(System.currentTimeMillis());
        }
        Date fechaFin = CrudClienteMembresia.sumarDias(fechaInicio, dias);

        return new PojoClienteMembresia(
                idClienteMembresia,
                cliente.id,
                membresia.getIdMembresia(),
                cliente.nombre,
                membresia.getNombre(),
                dias,
                precioMembresia,
                fechaInicio,
                fechaFin
        );
    }

    private void registrarAsignacion() {
        PojoClienteMembresia pv =
                obtenerAsignacionFormulario(0, null);

        if (pv == null) {
            return;
        }

        CrudClienteMembresia cv = new CrudClienteMembresia();
        int fila = cv.almacenar(pv);

        if (fila == 1) {
            cargarAsignaciones();
            limpiarFormulario();
            JOptionPane.showMessageDialog(null, "Membresia asignada correctamente");
        } else {
            String error = cv.getUltimoError();

            if (error == null || error.isEmpty()) {
                error = "Revise que exista la tabla cliente_membresia con las columnas correctas";
            }

            JOptionPane.showMessageDialog(null,
                    "ERROR, No se asigno la membresia\n\n" + error,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificarAsignacion() {
        int filaVista = tblMembresias.getSelectedRow();
        if (filaVista < 0) {
            JOptionPane.showMessageDialog(
                    null, "Seleccione una membresia asignada");
            return;
        }

        int filaModelo = tblMembresias.convertRowIndexToModel(filaVista);
        PojoClienteMembresia original =
                asignacionesMostradas.get(filaModelo);
        PojoClienteMembresia modificada = obtenerAsignacionFormulario(
                original.getIdClienteMembresia(),
                original.getFechaInicio()
        );

        if (modificada == null) {
            return;
        }

        CrudClienteMembresia cv = new CrudClienteMembresia();
        int resultado = cv.modificar(modificada);

        if (resultado == 1) {
            cargarAsignaciones();
            limpiarFormulario();
            JOptionPane.showMessageDialog(
                    null, "Membresia modificada correctamente");
        } else {
            String error = cv.getUltimoError();
            if (error == null || error.isEmpty()) {
                error = "No se encontro la membresia asignada";
            }

            JOptionPane.showMessageDialog(
                    null,
                    "ERROR, No se modifico la membresia\n\n" + error,
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void eliminarAsignacion() {
        DefaultTableModel modelo =
                (DefaultTableModel) tblMembresias.getModel();

        int fila = tblMembresias.getSelectedRow();

        if (fila < 0) {
            JOptionPane.showMessageDialog(null, "Seleccione una membresia asignada");
            return;
        }

        int idClienteMembresia = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
        CrudClienteMembresia cv = new CrudClienteMembresia();
        int eliminado = cv.eliminar(idClienteMembresia);

        if (eliminado == 1) {
            cargarAsignaciones();
            limpiarFormulario();
            JOptionPane.showMessageDialog(null, "Membresia eliminada correctamente");
        } else {
            String error = cv.getUltimoError();

            if (error == null || error.isEmpty()) {
                error = "No se encontro la membresia asignada";
            }

            JOptionPane.showMessageDialog(null,
                    "ERROR, No se elimino la membresia asignada\n\n" + error,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        tblMembresias.clearSelection();
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        if (cmbMembresiaPago.getItemCount() > 0) {
            cmbMembresiaPago.setSelectedIndex(0);
        }
        txtPrecio.setText("");
        cargarDatosMembresiaSeleccionada();
    }

    private void abrirRegistro() {
        JFrame frame = Registro.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    private void abrirAsistencias() {
        JFrame frame = Asistencias.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    private void abrirVenta() {
        JFrame frame = Venta.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    private void abrirVentasProductos() {
        JFrame frame = VentasProductos.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
        }
    }

    public static JFrame crearVentana() {
        JFrame frame = new JFrame("Membresias");
        frame.setContentPane(new Membresias().Main);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        return frame;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(InicioSesion::crearVentana);
    }

    private static class ClienteItem {
        private final int id;
        private final String nombre;

        private ClienteItem(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        public String toString() {
            return nombre;
        }
    }

}
