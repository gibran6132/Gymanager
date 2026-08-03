package Controlador;

import Modelo.PojoClienteMembresia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CrudClienteMembresia extends Conexion {

    private String ultimoError = "";

    public String getUltimoError() {
        return ultimoError;
    }

    public int almacenar(PojoClienteMembresia pojo) {
        ultimoError = "";
        String sql = "INSERT INTO cliente_membresia " +
                "(id_cliente, id_membresia, duracion_dias, precio, fecha_inicio, fecha_fin) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection con = conectar();

            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return 0;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, pojo.getIdCliente());
            ps.setInt(2, pojo.getIdMembresia());
            ps.setInt(3, pojo.getDuracionDias());
            ps.setBigDecimal(4, pojo.getPrecio());
            ps.setDate(5, pojo.getFechaInicio());
            ps.setDate(6, pojo.getFechaFin());
            return ps.executeUpdate();
        } catch (Exception e) {
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public int modificar(PojoClienteMembresia pojo) {
        ultimoError = "";
        String sql = "UPDATE cliente_membresia SET " +
                "id_cliente = ?, id_membresia = ?, duracion_dias = ?, " +
                "precio = ?, fecha_inicio = ?, fecha_fin = ? " +
                "WHERE id_cliente_membresia = ?";

        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return 0;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pojo.getIdCliente());
                ps.setInt(2, pojo.getIdMembresia());
                ps.setInt(3, pojo.getDuracionDias());
                ps.setBigDecimal(4, pojo.getPrecio());
                ps.setDate(5, pojo.getFechaInicio());
                ps.setDate(6, pojo.getFechaFin());
                ps.setInt(7, pojo.getIdClienteMembresia());
                return ps.executeUpdate();
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public List<PojoClienteMembresia> listar() {
        ultimoError = "";
        List<PojoClienteMembresia> asignaciones = new ArrayList<>();
        String sql = "SELECT cm.id_cliente_membresia, cm.id_cliente, cm.id_membresia, " +
                "c.nombre || ' ' || c.apellido AS cliente, m.nombre AS membresia, " +
                "cm.duracion_dias, cm.precio, cm.fecha_inicio, cm.fecha_fin " +
                "FROM cliente_membresia cm " +
                "INNER JOIN cliente c ON cm.id_cliente = c.id " +
                "INNER JOIN membresia m ON cm.id_membresia = m.id_membresia " +
                "ORDER BY cm.id_cliente_membresia";

        try {
            Connection con = conectar();

            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return asignaciones;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                PojoClienteMembresia asignacion = new PojoClienteMembresia(
                        rs.getInt("id_cliente_membresia"),
                        rs.getInt("id_cliente"),
                        rs.getInt("id_membresia"),
                        rs.getString("cliente"),
                        rs.getString("membresia"),
                        rs.getInt("duracion_dias"),
                        rs.getBigDecimal("precio"),
                        rs.getDate("fecha_inicio"),
                        rs.getDate("fecha_fin")
                );
                asignaciones.add(asignacion);
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return asignaciones;
    }

    public List<PojoClienteMembresia> consultar(String filtro) {
        ultimoError = "";
        List<PojoClienteMembresia> asignaciones = new ArrayList<>();
        String sql = "SELECT cm.id_cliente_membresia, cm.id_cliente, cm.id_membresia, " +
                "c.nombre || ' ' || c.apellido AS cliente, m.nombre AS membresia, " +
                "cm.duracion_dias, cm.precio, cm.fecha_inicio, cm.fecha_fin " +
                "FROM cliente_membresia cm " +
                "INNER JOIN cliente c ON cm.id_cliente = c.id " +
                "INNER JOIN membresia m ON cm.id_membresia = m.id_membresia " +
                "WHERE CAST(c.id AS TEXT) LIKE ? " +
                "OR LOWER(c.nombre) LIKE LOWER(?) " +
                "OR LOWER(c.apellido) LIKE LOWER(?) " +
                "OR LOWER(c.nombre || ' ' || c.apellido) LIKE LOWER(?) " +
                "ORDER BY cm.id_cliente_membresia";

        try {
            Connection con = conectar();

            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return asignaciones;
            }

            String busqueda = "%" + filtro + "%";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ps.setString(3, busqueda);
            ps.setString(4, busqueda);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                PojoClienteMembresia asignacion = new PojoClienteMembresia(
                        rs.getInt("id_cliente_membresia"),
                        rs.getInt("id_cliente"),
                        rs.getInt("id_membresia"),
                        rs.getString("cliente"),
                        rs.getString("membresia"),
                        rs.getInt("duracion_dias"),
                        rs.getBigDecimal("precio"),
                        rs.getDate("fecha_inicio"),
                        rs.getDate("fecha_fin")
                );
                asignaciones.add(asignacion);
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return asignaciones;
    }

    public int eliminar(int idClienteMembresia) {
        ultimoError = "";
        String sql = "DELETE FROM cliente_membresia WHERE id_cliente_membresia = ?";

        try {
            Connection con = conectar();

            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return 0;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idClienteMembresia);
            return ps.executeUpdate();
        } catch (Exception e) {
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public List<PojoClienteMembresia> listarVentasDia() {
        return listarVentas("WHERE cm.fecha_inicio = CURRENT_DATE");
    }

    public List<PojoClienteMembresia> listarVentasMes() {
        return listarVentas("WHERE EXTRACT(YEAR FROM cm.fecha_inicio) = EXTRACT(YEAR FROM CURRENT_DATE) " +
                "AND EXTRACT(MONTH FROM cm.fecha_inicio) = EXTRACT(MONTH FROM CURRENT_DATE)");
    }

    private List<PojoClienteMembresia> listarVentas(String condicion) {
        ultimoError = "";
        List<PojoClienteMembresia> ventas = new ArrayList<>();
        String sql = "SELECT cm.id_cliente_membresia, cm.id_cliente, cm.id_membresia, " +
                "c.nombre || ' ' || c.apellido AS cliente, m.nombre AS membresia, " +
                "cm.duracion_dias, cm.precio, cm.fecha_inicio, cm.fecha_fin " +
                "FROM cliente_membresia cm " +
                "INNER JOIN cliente c ON cm.id_cliente = c.id " +
                "INNER JOIN membresia m ON cm.id_membresia = m.id_membresia " +
                condicion + " " +
                "ORDER BY cm.fecha_inicio, cm.id_cliente_membresia";

        try {
            Connection con = conectar();

            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return ventas;
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                PojoClienteMembresia venta = new PojoClienteMembresia(
                        rs.getInt("id_cliente_membresia"),
                        rs.getInt("id_cliente"),
                        rs.getInt("id_membresia"),
                        rs.getString("cliente"),
                        rs.getString("membresia"),
                        rs.getInt("duracion_dias"),
                        rs.getBigDecimal("precio"),
                        rs.getDate("fecha_inicio"),
                        rs.getDate("fecha_fin")
                );
                ventas.add(venta);
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return ventas;
    }

    public static Date sumarDias(Date fecha, int dias) {
        long milisegundos = fecha.getTime() + (long) dias * 24 * 60 * 60 * 1000;
        return new Date(milisegundos);
    }
}
