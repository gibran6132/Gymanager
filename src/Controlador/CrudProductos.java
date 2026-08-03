package Controlador;

import Modelo.PojoLineaPedido;
import Modelo.PojoProducto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CrudProductos extends Conexion {
    private String ultimoError = "";

    public CrudProductos() {
        inicializarEsquema();
    }

    public String getUltimoError() {
        return ultimoError;
    }

    public boolean inicializarEsquema() {
        ultimoError = "";
        String producto = "CREATE TABLE IF NOT EXISTS producto (" +
                "id_producto SERIAL PRIMARY KEY, " +
                "nombre VARCHAR(100) NOT NULL, " +
                "descripcion VARCHAR(250) NOT NULL DEFAULT '', " +
                "precio NUMERIC(12,2) NOT NULL CHECK (precio > 0))";
        String pedido = "CREATE TABLE IF NOT EXISTS pedido (" +
                "id_pedido SERIAL PRIMARY KEY, " +
                "fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "total NUMERIC(12,2) NOT NULL CHECK (total >= 0))";
        String detalle = "CREATE TABLE IF NOT EXISTS detalle_pedido (" +
                "id_detalle SERIAL PRIMARY KEY, " +
                "id_pedido INTEGER NOT NULL REFERENCES pedido(id_pedido), " +
                "id_producto INTEGER REFERENCES producto(id_producto), " +
                "nombre_producto VARCHAR(100) NOT NULL, " +
                "precio_unitario NUMERIC(12,2) NOT NULL, " +
                "cantidad INTEGER NOT NULL CHECK (cantidad > 0), " +
                "subtotal NUMERIC(12,2) NOT NULL)";
        String[] migracionesProducto = {
                "ALTER TABLE producto ADD COLUMN IF NOT EXISTS " +
                        "descripcion VARCHAR(250) NOT NULL DEFAULT ''",
                "ALTER TABLE producto ADD COLUMN IF NOT EXISTS " +
                        "precio NUMERIC(12,2) NOT NULL DEFAULT 0",
                "ALTER TABLE producto ADD COLUMN IF NOT EXISTS " +
                        "categoria VARCHAR(100) NOT NULL DEFAULT 'General'",
                "ALTER TABLE producto ADD COLUMN IF NOT EXISTS " +
                        "stock INTEGER NOT NULL DEFAULT 0",
                "ALTER TABLE producto ALTER COLUMN categoria " +
                        "SET DEFAULT 'General'",
                "ALTER TABLE producto ALTER COLUMN stock SET DEFAULT 0"
        };

        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return false;
            }
            try (Statement st = con.createStatement()) {
                st.execute(producto);
                st.execute(pedido);
                st.execute(detalle);
                for (String migracion : migracionesProducto) {
                    st.execute(migracion);
                }
            }
            return true;
        } catch (Exception e) {
            ultimoError = e.getMessage();
            return false;
        }
    }

    public List<PojoProducto> listar() {
        ultimoError = "";
        List<PojoProducto> productos = new ArrayList<>();
        String sql = "SELECT id_producto, nombre, descripcion, precio " +
                "FROM producto ORDER BY nombre, id_producto";
        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return productos;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(leerProducto(rs));
                }
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
        }
        return productos;
    }

    public PojoProducto buscarPorId(int idProducto) {
        ultimoError = "";
        String sql = "SELECT id_producto, nombre, descripcion, precio " +
                "FROM producto WHERE id_producto = ?";
        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idProducto);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? leerProducto(rs) : null;
                }
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
            return null;
        }
    }

    public PojoProducto almacenar(String nombre, String descripcion,
                                  java.math.BigDecimal precio) {
        ultimoError = "";
        String sql = "INSERT INTO producto (nombre, descripcion, precio) " +
                "VALUES (?, ?, ?) RETURNING id_producto";
        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nombre);
                ps.setString(2, descripcion);
                ps.setBigDecimal(3, precio);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new PojoProducto(
                                rs.getInt(1), nombre, descripcion, precio);
                    }
                }
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
        }
        return null;
    }

    public boolean modificar(PojoProducto producto) {
        ultimoError = "";
        String sql = "UPDATE producto SET nombre = ?, descripcion = ?, " +
                "precio = ? WHERE id_producto = ?";
        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, producto.getNombre());
                ps.setString(2, producto.getDescripcion());
                ps.setBigDecimal(3, producto.getPrecio());
                ps.setInt(4, producto.getIdProducto());
                return ps.executeUpdate() == 1;
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
            return false;
        }
    }

    public int finalizarPedido(List<PojoLineaPedido> lineas) {
        ultimoError = "";
        if (lineas == null || lineas.isEmpty()) {
            ultimoError = "El pedido no contiene productos";
            return 0;
        }

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (PojoLineaPedido linea : lineas) {
            total = total.add(linea.getSubtotal());
        }

        String insertarPedido =
                "INSERT INTO pedido (total) VALUES (?) RETURNING id_pedido";
        String insertarDetalle = "INSERT INTO detalle_pedido " +
                "(id_pedido, id_producto, nombre_producto, precio_unitario, " +
                "cantidad, subtotal) VALUES (?, ?, ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = conectar();
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return 0;
            }
            con.setAutoCommit(false);
            int idPedido;
            try (PreparedStatement ps = con.prepareStatement(insertarPedido)) {
                ps.setBigDecimal(1, total);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException(
                                "No se pudo obtener el ID del pedido");
                    }
                    idPedido = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertarDetalle)) {
                for (PojoLineaPedido linea : lineas) {
                    PojoProducto producto = linea.getProducto();
                    ps.setInt(1, idPedido);
                    if (producto.getIdProducto() > 0) {
                        ps.setInt(2, producto.getIdProducto());
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    ps.setString(3, producto.getNombre());
                    ps.setBigDecimal(4, producto.getPrecio());
                    ps.setInt(5, linea.getCantidad());
                    ps.setBigDecimal(6, linea.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
            return idPedido;
        } catch (Exception e) {
            ultimoError = e.getMessage();
            if (con != null) {
                try {
                    con.rollback();
                } catch (Exception ignored) {
                }
            }
            return 0;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private PojoProducto leerProducto(ResultSet rs) throws Exception {
        return new PojoProducto(
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBigDecimal("precio")
        );
    }
}
