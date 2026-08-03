package Vista;

import Controlador.CrudRegistro;
import Controlador.RespaldoBaseDatos;
import Modelo.PojoCliente;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Registro {
    private JPanel Main;
    private JLabel lblTitle;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JComboBox cmbMembresia;
    private JButton btnRegis;
    private JButton btnEliminar;
    private JButton btnModificar;
    private JButton btnNavRegistro;
    private JButton btnNavMembresias;
    private JButton btnNavAsistencias;
    private JButton btnNavReportes;
    private JButton btnNavVentas;
    private JButton btnNavInicio;
    private JButton btnRespaldarBD;
    private JButton btnRestaurarBD;
    private JTable tblClientes;
    private JLabel lblGym;
    private JLabel lblLogo;
    private JButton btnAyuda;

    private void createUIComponents() {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Nombre");
            modelo.addColumn("Apellido");
            modelo.addColumn("Teléfono");
            modelo.addColumn("Correo");
            modelo.addColumn("Membresía");

            tblClientes = new JTable(modelo);
            EstiloTabla.aplicar(tblClientes);
    }

    public Registro() {
        lblLogo.setIcon(RecursosVista.cargarIcono(
                "LOGOWOLGYM.png", 150, 150));

        aplicarColorBotones();

        cargarClientes();

        btnRegis.addActionListener(e -> {registrarCliente();});

        btnModificar.addActionListener(e -> {modificarCliente();});

        btnEliminar.addActionListener(e -> {eliminarCliente();});
        btnNavInicio.addActionListener(e -> {abrirInicio();});
        btnNavRegistro.addActionListener(e -> {cargarClientes();});
        btnNavMembresias.addActionListener(e -> {abrirMembresias();});
        btnNavAsistencias.addActionListener(e -> {abrirAsistencias();});
        btnNavVentas.addActionListener(e -> {abrirVentasProductos();});
        btnNavReportes.addActionListener(e -> {abrirVenta();});
        btnRespaldarBD.addActionListener(e -> respaldarBaseDatos());
        btnRestaurarBD.addActionListener(e -> restaurarBaseDatos());
        btnAyuda.addActionListener(e -> RecursosVista.mostrarAyuda(Main));

        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarClienteSeleccionado();
            }
        });
    }

    public JPanel getMain() {
        return Main;
    }

    private void aplicarColorBotones() {
        Color azulPanel = new Color(-15774591);
        JButton[] botones = {
                btnRegis,
                btnModificar,
                btnEliminar,
                btnNavInicio,
                btnAyuda,
                btnNavRegistro,
                btnNavMembresias,
                btnNavAsistencias,
                btnNavVentas,
                btnNavReportes,
                btnRespaldarBD,
                btnRestaurarBD
        };

        for (JButton boton : botones) {
            boton.setBackground(azulPanel);
            boton.setForeground(Color.WHITE);
            boton.setOpaque(true);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
        }
    }

    private void abrirMembresias() {
        JFrame frame = Membresias.crearVentana();
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Window ventanaActual = SwingUtilities.getWindowAncestor(Main);
        if (ventanaActual != null) {
            ventanaActual.dispose();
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

    private void respaldarBaseDatos() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar respaldo de la base de datos");
        selector.setFileFilter(new FileNameExtensionFilter(
                "Respaldo de PostgreSQL (*.backup)", "backup"));

        String fecha = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"));
        selector.setSelectedFile(new File("gym_" + fecha + ".backup"));

        if (selector.showSaveDialog(Main) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File destino = agregarExtensionBackup(selector.getSelectedFile());
        if (destino.exists()) {
            int respuesta = JOptionPane.showConfirmDialog(
                    Main,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar respaldo",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        ejecutarTareaBaseDatos(
                "Creando respaldo...",
                () -> RespaldoBaseDatos.respaldar(destino),
                "Respaldo creado correctamente:\n" + destino.getAbsolutePath(),
                false
        );
    }

    private void restaurarBaseDatos() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar respaldo de la base de datos");
        selector.setFileFilter(new FileNameExtensionFilter(
                "Respaldo de PostgreSQL (*.backup)", "backup"));

        if (selector.showOpenDialog(Main) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File respaldo = selector.getSelectedFile();
        if (!respaldo.isFile()) {
            JOptionPane.showMessageDialog(
                    Main,
                    "El archivo seleccionado no existe",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                Main,
                "La restauracion reemplazara los datos actuales.\n" +
                        "¿Desea continuar?",
                "Confirmar restauracion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        ejecutarTareaBaseDatos(
                "Restaurando base de datos...",
                () -> RespaldoBaseDatos.restaurar(respaldo),
                "Base de datos restaurada correctamente",
                true
        );
    }

    private File agregarExtensionBackup(File archivo) {
        if (archivo.getName().toLowerCase().endsWith(".backup")) {
            return archivo;
        }
        return new File(archivo.getParentFile(), archivo.getName() + ".backup");
    }

    private void ejecutarTareaBaseDatos(
            String mensajeEspera,
            TareaBaseDatos tarea,
            String mensajeExito,
            boolean actualizarClientes) {
        JDialog espera = crearDialogoEspera(mensajeEspera);

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tarea.ejecutar();
                return null;
            }

            @Override
            protected void done() {
                espera.dispose();
                try {
                    get();
                    if (actualizarClientes) {
                        cargarClientes();
                        limpiarCampos();
                    }
                    JOptionPane.showMessageDialog(Main, mensajeExito);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    JOptionPane.showMessageDialog(
                            Main,
                            "No se pudo completar la operacion:\n" + causa.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
        espera.setVisible(true);
    }

    private JDialog crearDialogoEspera(String mensaje) {
        Window propietario = SwingUtilities.getWindowAncestor(Main);
        JDialog dialogo = new JDialog(propietario, "Base de datos",
                Dialog.ModalityType.APPLICATION_MODAL);
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JProgressBar progreso = new JProgressBar();
        progreso.setIndeterminate(true);
        panel.add(new JLabel(mensaje), BorderLayout.NORTH);
        panel.add(progreso, BorderLayout.CENTER);
        dialogo.setContentPane(panel);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(Main);
        dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        return dialogo;
    }

    @FunctionalInterface
    private interface TareaBaseDatos {
        void ejecutar() throws Exception;
    }

    public static JFrame crearVentana() {
        JFrame frame = new JFrame("Registro");
        frame.setContentPane(new Registro().Main);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        return frame;
    }

    private void cargarClientes() {

        DefaultTableModel modelo =
                (DefaultTableModel) tblClientes.getModel();

        modelo.setRowCount(0);

        CrudRegistro cv = new CrudRegistro();

        for (PojoCliente cliente : cv.listar()) {
            modelo.addRow(new Object[]{
                    cliente.getId(),
                    cliente.getNombre(),
                    cliente.getApellido(),
                    cliente.getTelefono(),
                    cliente.getCorreo(),
                    cliente.getMembresia()
            });
        }
    }

    private void cargarClienteSeleccionado() {

        DefaultTableModel modelo =
                (DefaultTableModel) tblClientes.getModel();

        int fila = tblClientes.getSelectedRow();

        if (fila >= 0) {
            txtNombre.setText(modelo.getValueAt(fila, 1).toString());
            txtApellido.setText(modelo.getValueAt(fila, 2).toString());
            txtTelefono.setText(modelo.getValueAt(fila, 3).toString());
            txtCorreo.setText(modelo.getValueAt(fila, 4).toString());
            cmbMembresia.setSelectedItem(modelo.getValueAt(fila, 5).toString());
        }
    }

    private void eliminarCliente() {

        DefaultTableModel modelo =
                (DefaultTableModel) tblClientes.getModel();

        int fila = tblClientes.getSelectedRow();

        if(fila >= 0){
            int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
            String cliente = modelo.getValueAt(fila, 1) + " " +
                    modelo.getValueAt(fila, 2);

            int respuesta = JOptionPane.showConfirmDialog(
                    Main,
                    "¿Desea eliminar a " + cliente + "?\n" +
                            "Tambien se eliminaran todas sus membresias asignadas.",
                    "Confirmar eliminacion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (respuesta != JOptionPane.YES_OPTION) {
                return;
            }

            CrudRegistro cv = new CrudRegistro();
            int eliminado = cv.eliminar(id);

            if (eliminado == 1) {
                cargarClientes();
                limpiarCampos();
                JOptionPane.showMessageDialog(null, "Cliente eliminado correctamente");
            } else {
                String error = cv.getUltimoError();
                if (error == null || error.trim().isEmpty()) {
                    error = "No se pudo eliminar el cliente";
                }
                JOptionPane.showMessageDialog(null,
                        "ERROR, No se elimino de la base de datos\n\n" + error,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }else{
            JOptionPane.showMessageDialog(null,"Seleccione un cliente");
        }
    }

    private PojoCliente obtenerClienteFormulario(int id) {

        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (nombre.isEmpty() ||
                apellido.isEmpty() ||
                telefono.isEmpty() ||
                correo.isEmpty()) {

            JOptionPane.showMessageDialog(null,
                    "Todos los campos son obligatorios",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!nombre.matches("[\\p{L}\\s]+")) {
            JOptionPane.showMessageDialog(null,
                    "El nombre solo debe contener letras",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!apellido.matches("[\\p{L}\\s]+")) {
            JOptionPane.showMessageDialog(null,
                    "El apellido solo debe contener letras",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!telefono.matches("\\d+")) {
            JOptionPane.showMessageDialog(null,
                    "El telefono solo debe contener numeros",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!correo.contains("@") ||
                !correo.contains(".")) {
            JOptionPane.showMessageDialog(null,
                    "Correo invalido",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }

        String membresia = cmbMembresia.getSelectedItem().toString();
        return new PojoCliente(id, correo, membresia, telefono, nombre, apellido);
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtApellido.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        cmbMembresia.setSelectedIndex(0);
        tblClientes.clearSelection();
    }

    private void registrarCliente() {

        PojoCliente pv = obtenerClienteFormulario(0);

        if (pv == null) {
            return;
        }

        CrudRegistro cv = new CrudRegistro();
        int fila = cv.almacenar(pv);
        if (fila == 1) {
            JOptionPane.showMessageDialog(null, "Registrado");
            cargarClientes();
        } else {
            JOptionPane.showMessageDialog(null,
                    "ERROR, No registrado",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

            limpiarCampos();

            JOptionPane.showMessageDialog(
                    null,
                    "Cliente registrado correctamente"
            );
        }

        private void modificarCliente() {

            DefaultTableModel modelo =
                    (DefaultTableModel) tblClientes.getModel();

            int fila = tblClientes.getSelectedRow();

            if (fila < 0) {
                JOptionPane.showMessageDialog(null, "Seleccione un cliente");
                return;
            }

            int id = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
            PojoCliente pv = obtenerClienteFormulario(id);

            if (pv == null) {
                return;
            }

            CrudRegistro cv = new CrudRegistro();
            int modificado = cv.modificar(pv);

            if (modificado == 1) {
                cargarClientes();
                limpiarCampos();
                JOptionPane.showMessageDialog(null, "Cliente modificado correctamente");
            } else {
                JOptionPane.showMessageDialog(null,
                        "ERROR, No se modifico de la base de datos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        public static void main (String[]args){
            SwingUtilities.invokeLater(InicioSesion::crearVentana);
        }
    }
