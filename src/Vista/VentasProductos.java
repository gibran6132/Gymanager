package Vista;

import Controlador.CrudProductos;
import Modelo.PojoLineaPedido;
import Modelo.PojoProducto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VentasProductos {
    private static final Color AZUL = new Color(-15774591);
    private JPanel main;
    private JLabel lblLogo;
    private JButton btnNavInicio;
    private JButton btnAyuda;
    private JButton btnNavRegistro;
    private JButton btnNavMembresias;
    private JButton btnNavAsistencias;
    private JButton btnNavVentas;
    private JButton btnNavReportes;
    private JButton btnNuevoProducto;
    private JButton btnEditarProducto;
    private JButton btnAgregarId;
    private JButton btnAgregarVisual;
    private JButton btnQuitar;
    private JButton btnCancelar;
    private JButton btnFinalizar;
    private JTextField txtId;
    private JLabel lblTotal;
    private JTable tablaCatalogo;
    private JTable tablaPedido;
    private final CrudProductos crud = new CrudProductos();
    private final Map<Integer, PojoLineaPedido> pedido = new LinkedHashMap<>();
    private DefaultTableModel modeloCatalogo;
    private DefaultTableModel modeloPedido;
    private List<PojoProducto> catalogo = new ArrayList<>();

    private void createUIComponents() {
        modeloCatalogo = modeloNoEditable(
                "ID", "Producto", "Descripcion", "Precio");
        modeloPedido = modeloNoEditable(
                "ID", "Producto", "Precio", "Cantidad", "Subtotal");
        tablaCatalogo = new JTable(modeloCatalogo);
        tablaPedido = new JTable(modeloPedido);
        EstiloTabla.aplicar(tablaCatalogo);
        EstiloTabla.aplicar(tablaPedido);
        tablaCatalogo.setRowSelectionAllowed(true);
        tablaCatalogo.setColumnSelectionAllowed(false);
    }

    public VentasProductos() {
        lblLogo.setIcon(RecursosVista.cargarIcono(
                "LOGOWOLGYM.png", 150, 150));
        aplicarColorBotones();
        cargarCatalogo();
        mostrarErrorInicializacion();

        btnNuevoProducto.addActionListener(e -> agregarProducto());
        btnEditarProducto.addActionListener(e -> editarProducto());
        btnAgregarId.addActionListener(e -> agregarPorId());
        btnAgregarVisual.addActionListener(e -> agregarSeleccionado());
        txtId.addActionListener(e -> agregarPorId());
        tablaCatalogo.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    agregarSeleccionado();
                }
            }
        });
        tablaCatalogo.getInputMap(
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
                KeyStroke.getKeyStroke("ENTER"), "agregarProductoSeleccionado");
        tablaCatalogo.getActionMap().put(
                "agregarProductoSeleccionado", new AbstractAction() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        agregarSeleccionado();
                    }
                });
        btnQuitar.addActionListener(e -> quitarUnidad());
        btnCancelar.addActionListener(e -> cancelarPedido());
        btnFinalizar.addActionListener(e -> finalizarPedido());
        btnNavInicio.addActionListener(
                e -> cambiarVentana(Inicio.crearVentana()));
        btnAyuda.addActionListener(e -> RecursosVista.mostrarAyuda(main));
        btnNavRegistro.addActionListener(
                e -> cambiarVentana(Registro.crearVentana()));
        btnNavMembresias.addActionListener(
                e -> cambiarVentana(Membresias.crearVentana()));
        btnNavAsistencias.addActionListener(
                e -> cambiarVentana(Asistencias.crearVentana()));
        btnNavVentas.addActionListener(e -> cargarCatalogo());
        btnNavReportes.addActionListener(
                e -> cambiarVentana(Venta.crearVentana()));
    }

    private DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void aplicarColorBotones() {
        JButton[] botones = {
                btnNavInicio, btnAyuda, btnNavRegistro, btnNavMembresias,
                btnNavAsistencias, btnNavVentas, btnNavReportes,
                btnNuevoProducto, btnEditarProducto, btnAgregarId,
                btnAgregarVisual, btnQuitar, btnCancelar, btnFinalizar
        };
        for (JButton boton : botones) {
            boton.setBackground(AZUL);
            boton.setForeground(Color.WHITE);
            boton.setOpaque(true);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
        }
    }

    private void cargarCatalogo() {
        catalogo = crud.listar();
        modeloCatalogo.setRowCount(0);
        for (PojoProducto producto : catalogo) {
            modeloCatalogo.addRow(new Object[]{
                    producto.getIdProducto(),
                    producto.getNombre(),
                    producto.getDescripcion(),
                    moneda(producto.getPrecio())
            });
        }
    }

    private void mostrarErrorInicializacion() {
        if (!crud.getUltimoError().isEmpty()) {
            JOptionPane.showMessageDialog(
                    main,
                    "No se pudo preparar el modulo de ventas:\n" +
                            crud.getUltimoError(),
                    "Base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void agregarProducto() {
        JTextField nombre = new JTextField();
        JTextArea descripcion = new JTextArea(3, 24);
        descripcion.setLineWrap(true);
        descripcion.setWrapStyleWord(true);
        JTextField precio = new JTextField();
        JPanel formulario = new JPanel(new GridLayout(0, 1, 4, 4));
        formulario.add(new JLabel("Nombre del producto:"));
        formulario.add(nombre);
        formulario.add(new JLabel("Breve descripcion:"));
        formulario.add(new JScrollPane(descripcion));
        formulario.add(new JLabel("Precio:"));
        formulario.add(precio);

        if (JOptionPane.showConfirmDialog(
                main, formulario, "Nuevo producto",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String nombreLimpio = nombre.getText().trim();
        String descripcionLimpia = descripcion.getText().trim();
        if (nombreLimpio.isEmpty() || descripcionLimpia.isEmpty()) {
            mensaje("El nombre y la descripcion son obligatorios.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal importe;
        try {
            importe = new BigDecimal(precio.getText().trim().replace(",", "."))
                    .setScale(2, RoundingMode.HALF_UP);
            if (importe.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            mensaje("Escriba un precio numerico mayor que cero.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        PojoProducto producto = crud.almacenar(
                nombreLimpio, descripcionLimpia, importe);
        if (producto == null) {
            mensaje("No se pudo guardar el producto:\n" +
                    crud.getUltimoError(), JOptionPane.ERROR_MESSAGE);
            return;
        }
        cargarCatalogo();
        mensaje("Producto registrado con el ID " +
                producto.getIdProducto() + ".", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarProducto() {
        PojoProducto original = obtenerProductoSeleccionado();
        if (original == null) {
            return;
        }
        int id = original.getIdProducto();

        JTextField nombre = new JTextField(original.getNombre());
        JTextArea descripcion = new JTextArea(
                original.getDescripcion(), 3, 24);
        descripcion.setLineWrap(true);
        descripcion.setWrapStyleWord(true);
        JTextField precio = new JTextField(
                original.getPrecio().setScale(
                        2, RoundingMode.HALF_UP).toPlainString());
        JPanel formulario = new JPanel(new GridLayout(0, 1, 4, 4));
        formulario.add(new JLabel("Nombre del producto:"));
        formulario.add(nombre);
        formulario.add(new JLabel("Breve descripcion:"));
        formulario.add(new JScrollPane(descripcion));
        formulario.add(new JLabel("Precio:"));
        formulario.add(precio);

        if (JOptionPane.showConfirmDialog(
                main, formulario, "Editar producto ID " + id,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String nombreLimpio = nombre.getText().trim();
        String descripcionLimpia = descripcion.getText().trim();
        BigDecimal importe;
        try {
            importe = new BigDecimal(precio.getText().trim().replace(",", "."))
                    .setScale(2, RoundingMode.HALF_UP);
            if (nombreLimpio.isEmpty() || descripcionLimpia.isEmpty() ||
                    importe.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException();
            }
        } catch (Exception e) {
            mensaje("Complete nombre y descripcion, y use un precio " +
                            "mayor que cero.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!crud.modificar(new PojoProducto(
                id, nombreLimpio, descripcionLimpia, importe))) {
            mensaje("No se pudo modificar el producto:\n" +
                    crud.getUltimoError(), JOptionPane.ERROR_MESSAGE);
            return;
        }
        pedido.remove(id);
        actualizarPedido();
        cargarCatalogo();
        mensaje("Producto actualizado correctamente.",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void agregarPorId() {
        int id;
        try {
            id = Integer.parseInt(txtId.getText().trim());
        } catch (NumberFormatException e) {
            mensaje("Escriba un ID de producto valido.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        PojoProducto producto = crud.buscarPorId(id);
        if (producto == null) {
            String detalle = crud.getUltimoError().isEmpty()
                    ? "No existe un producto con el ID " + id + "."
                    : "No se pudo consultar el producto:\n" + crud.getUltimoError();
            mensaje(detalle, JOptionPane.WARNING_MESSAGE);
            return;
        }
        agregarAlPedido(producto);
        txtId.setText("");
        txtId.requestFocusInWindow();
    }

    private void agregarSeleccionado() {
        PojoProducto producto = obtenerProductoSeleccionado();
        if (producto != null) {
            agregarAlPedido(producto);
        }
    }

    private PojoProducto obtenerProductoSeleccionado() {
        int filaVista = tablaCatalogo.getSelectedRow();
        if (filaVista < 0) {
            mensaje("Seleccione un producto del catalogo.",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int fila = tablaCatalogo.convertRowIndexToModel(filaVista);
        Object valorId = modeloCatalogo.getValueAt(fila, 0);
        int id;
        try {
            id = valorId instanceof Number
                    ? ((Number) valorId).intValue()
                    : Integer.parseInt(valorId.toString());
        } catch (Exception e) {
            mensaje("No se pudo identificar el producto seleccionado.",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }

        PojoProducto producto = crud.buscarPorId(id);
        if (producto == null) {
            String detalle = crud.getUltimoError().isEmpty()
                    ? "El producto seleccionado ya no existe. " +
                    "Actualice el catalogo."
                    : "No se pudo consultar el producto:\n" +
                    crud.getUltimoError();
            mensaje(detalle, JOptionPane.WARNING_MESSAGE);
        }
        return producto;
    }

    private void agregarAlPedido(PojoProducto producto) {
        if (producto.getPrecio() == null ||
                producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            mensaje("Este producto todavia no tiene un precio valido.\n" +
                            "Seleccione \"Editar seleccionado\" para asignarlo.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        PojoLineaPedido linea = pedido.get(producto.getIdProducto());
        if (linea == null) {
            pedido.put(producto.getIdProducto(),
                    new PojoLineaPedido(producto, 1));
        } else {
            linea.setCantidad(linea.getCantidad() + 1);
        }
        actualizarPedido();
    }

    private void quitarUnidad() {
        int filaVista = tablaPedido.getSelectedRow();
        if (filaVista < 0) {
            mensaje("Seleccione un producto del pedido.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int fila = tablaPedido.convertRowIndexToModel(filaVista);
        int id = Integer.parseInt(modeloPedido.getValueAt(fila, 0).toString());
        PojoLineaPedido linea = pedido.get(id);
        if (linea == null) {
            return;
        }
        if (linea.getCantidad() <= 1) {
            pedido.remove(id);
        } else {
            linea.setCantidad(linea.getCantidad() - 1);
        }
        actualizarPedido();
    }

    private void cancelarPedido() {
        if (pedido.isEmpty()) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(
                main, "Se vaciara el pedido actual. ¿Desea continuar?",
                "Cancelar pedido", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            pedido.clear();
            actualizarPedido();
        }
    }

    private void finalizarPedido() {
        if (pedido.isEmpty()) {
            mensaje("Agregue al menos un producto al pedido.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal total = calcularTotal();
        int respuesta = JOptionPane.showConfirmDialog(
                main,
                "Total del pedido: " + moneda(total) +
                        "\n¿Desea terminar y registrar la venta?",
                "Terminar pedido",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        int idPedido = crud.finalizarPedido(new ArrayList<>(pedido.values()));
        if (idPedido == 0) {
            mensaje("No se pudo registrar el pedido:\n" +
                    crud.getUltimoError(), JOptionPane.ERROR_MESSAGE);
            return;
        }
        pedido.clear();
        actualizarPedido();
        mensaje("Pedido #" + idPedido + " registrado correctamente.\n" +
                        "Ingreso registrado: " + moneda(total),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarPedido() {
        modeloPedido.setRowCount(0);
        for (PojoLineaPedido linea : pedido.values()) {
            PojoProducto producto = linea.getProducto();
            modeloPedido.addRow(new Object[]{
                    producto.getIdProducto(),
                    producto.getNombre(),
                    moneda(producto.getPrecio()),
                    linea.getCantidad(),
                    moneda(linea.getSubtotal())
            });
        }
        lblTotal.setText("Total: " + moneda(calcularTotal()));
    }

    private BigDecimal calcularTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (PojoLineaPedido linea : pedido.values()) {
            total = total.add(linea.getSubtotal());
        }
        return total;
    }

    private String moneda(BigDecimal valor) {
        return "$" + valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private void mensaje(String texto, int tipo) {
        JOptionPane.showMessageDialog(main, texto, "Ventas", tipo);
    }

    private void cambiarVentana(JFrame nuevaVentana) {
        nuevaVentana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Window actual = SwingUtilities.getWindowAncestor(main);
        if (actual != null) {
            actual.dispose();
        }
    }

    public JPanel getMain() {
        return main;
    }

    public static JFrame crearVentana() {
        JFrame frame = new JFrame("Ventas de productos - GYMANAGER");
        frame.setContentPane(new VentasProductos().getMain());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        return frame;
    }
}
