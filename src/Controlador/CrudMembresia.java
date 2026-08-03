package Controlador;

import Modelo.PojoMembresia;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CrudMembresia extends Conexion {

    public int almacenar(PojoMembresia pojo) {
        String sql = "INSERT INTO membresia (nombre, duracion_dias, precio) VALUES (?, ?, ?)";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ps.setString(1, pojo.getNombre());
            ps.setInt(2, pojo.getDuracionDias());
            ps.setBigDecimal(3, pojo.getPrecio());
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public List<PojoMembresia> listar() {
        List<PojoMembresia> membresias = new ArrayList<>();
        String sql = "SELECT id_membresia, nombre, duracion_dias, precio FROM membresia " +
                "ORDER BY CASE nombre " +
                "WHEN 'Dia' THEN 1 " +
                "WHEN 'Mes' THEN 2 " +
                "WHEN 'Año' THEN 3 " +
                "ELSE 4 END, id_membresia";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                PojoMembresia membresia = new PojoMembresia(
                        rs.getInt("id_membresia"),
                        rs.getString("nombre"),
                        rs.getInt("duracion_dias"),
                        rs.getBigDecimal("precio")
                );
                membresias.add(membresia);
            }
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return membresias;
    }

    public List<PojoMembresia> listarOpcionesPago() {
        List<PojoMembresia> membresias = new ArrayList<>();
        String sql = "SELECT id_membresia, nombre, duracion_dias, precio FROM membresia " +
                "WHERE nombre IN ('Dia', 'Mes', 'Año') " +
                "ORDER BY CASE nombre " +
                "WHEN 'Dia' THEN 1 " +
                "WHEN 'Mes' THEN 2 " +
                "WHEN 'Año' THEN 3 " +
                "END";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                PojoMembresia membresia = new PojoMembresia(
                        rs.getInt("id_membresia"),
                        rs.getString("nombre"),
                        obtenerDuracionPorNombre(rs.getString("nombre")),
                        rs.getBigDecimal("precio")
                );
                membresias.add(membresia);
            }
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return membresias;
    }

    private int obtenerDuracionPorNombre(String nombre) {
        if ("Dia".equals(nombre)) {
            return 1;
        }
        if ("Mes".equals(nombre)) {
            return 30;
        }
        if ("Año".equals(nombre)) {
            return 365;
        }
        return 0;
    }

    public PojoMembresia buscarPorNombre(String nombre) {
        String sql = "SELECT id_membresia, nombre, duracion_dias, precio FROM membresia WHERE nombre = ?";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new PojoMembresia(
                        rs.getInt("id_membresia"),
                        rs.getString("nombre"),
                        obtenerDuracionPorNombre(rs.getString("nombre")),
                        rs.getBigDecimal("precio")
                );
            }
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return null;
    }

    public PojoMembresia buscarOCrearPorNombre(String nombre, int duracionDias, BigDecimal precio) {
        PojoMembresia membresia = buscarPorNombre(nombre);

        if (membresia != null) {
            return membresia;
        }

        String sql = "INSERT INTO membresia (nombre, duracion_dias, precio) VALUES (?, ?, ?)";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setInt(2, duracionDias);
            ps.setBigDecimal(3, precio);

            int fila = ps.executeUpdate();

            if (fila == 1) {
                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    return new PojoMembresia(
                            rs.getInt(1),
                            nombre,
                            duracionDias,
                            precio
                    );
                }
            }
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return buscarPorNombre(nombre);
    }
}
