package Controlador;

import Modelo.PojoIngreso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CrudIngresos extends Conexion {
    private String ultimoError = "";

    public String getUltimoError() {
        return ultimoError;
    }

    public List<PojoIngreso> listarDia() {
        return listar("WHERE fecha::date = CURRENT_DATE");
    }

    public List<PojoIngreso> listarMes() {
        return listar("WHERE EXTRACT(YEAR FROM fecha) = EXTRACT(YEAR FROM CURRENT_DATE) " +
                "AND EXTRACT(MONTH FROM fecha) = EXTRACT(MONTH FROM CURRENT_DATE)");
    }

    private List<PojoIngreso> listar(String condicion) {
        ultimoError = "";
        new CrudProductos().inicializarEsquema();
        List<PojoIngreso> ingresos = new ArrayList<>();
        String sql = "SELECT id, tipo, descripcion, fecha, importe FROM (" +
                "SELECT 'M-' || cm.id_cliente_membresia AS id, " +
                "'Membresia' AS tipo, " +
                "c.nombre || ' ' || c.apellido || ' - ' || m.nombre AS descripcion, " +
                "cm.fecha_inicio::timestamp AS fecha, cm.precio AS importe " +
                "FROM cliente_membresia cm " +
                "INNER JOIN cliente c ON cm.id_cliente = c.id " +
                "INNER JOIN membresia m ON cm.id_membresia = m.id_membresia " +
                "UNION ALL " +
                "SELECT 'P-' || p.id_pedido AS id, 'Productos' AS tipo, " +
                "'Pedido #' || p.id_pedido || ' (' || COALESCE(SUM(d.cantidad), 0) || " +
                "' articulos)' AS descripcion, p.fecha, p.total AS importe " +
                "FROM pedido p LEFT JOIN detalle_pedido d ON p.id_pedido = d.id_pedido " +
                "GROUP BY p.id_pedido, p.fecha, p.total" +
                ") ingresos " + condicion + " ORDER BY fecha DESC, id DESC";

        try (Connection con = conectar()) {
            if (con == null) {
                ultimoError = "No hay conexion con la base de datos";
                return ingresos;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp fecha = rs.getTimestamp("fecha");
                    ingresos.add(new PojoIngreso(
                            rs.getString("id"),
                            rs.getString("tipo"),
                            rs.getString("descripcion"),
                            fecha,
                            rs.getBigDecimal("importe")
                    ));
                }
            }
        } catch (Exception e) {
            ultimoError = e.getMessage();
        }
        return ingresos;
    }
}
