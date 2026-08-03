package Controlador;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Modelo.PojoCliente;

public class CrudRegistro extends Conexion {

    private String ultimoError = "";

    public String getUltimoError() {
        return ultimoError;
    }

    public int almacenar(PojoCliente pojo) {
        String sql = "INSERT INTO cliente (nombre,apellido,telefono,membresia,correo) VALUES (?,?,?,?,?)";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ps.setString(1, pojo.getNombre());
            ps.setString(2, pojo.getApellido());
            ps.setString(3, pojo.getTelefono());
            ps.setString(4, pojo.getMembresia());
            ps.setString(5, pojo.getCorreo());
            return ps.executeUpdate();
        }catch(Exception e){
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public List<PojoCliente> listar() {
        List<PojoCliente> clientes = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, telefono, membresia, correo FROM cliente ORDER BY id";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                PojoCliente cliente = new PojoCliente(
                        rs.getInt("id"),
                        rs.getString("correo"),
                        rs.getString("membresia"),
                        rs.getString("telefono"),
                        rs.getString("nombre"),
                        rs.getString("apellido")
                );
                clientes.add(cliente);
            }
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return clientes;
    }

    public int eliminar(int id) {
        ultimoError = "";
        String eliminarMembresias =
                "DELETE FROM cliente_membresia WHERE id_cliente = ?";
        String eliminarCliente =
                "DELETE FROM cliente WHERE id = ?";
        Connection con = conectar();

        if (con == null) {
            ultimoError = "No hay conexion con la base de datos";
            return 0;
        }

        try {
            con.setAutoCommit(false);

            try (PreparedStatement psMembresias =
                         con.prepareStatement(eliminarMembresias);
                 PreparedStatement psCliente =
                         con.prepareStatement(eliminarCliente)) {
                psMembresias.setInt(1, id);
                psMembresias.executeUpdate();

                psCliente.setInt(1, id);
                int eliminados = psCliente.executeUpdate();

                if (eliminados == 1) {
                    con.commit();
                    return 1;
                }

                con.rollback();
                ultimoError = "No se encontro el cliente";
            }
        } catch (Exception e) {
            try {
                con.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            ultimoError = e.getMessage();
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        } finally {
            try {
                con.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
        return 0;
    }

    public int modificar(PojoCliente pojo) {
        String sql = "UPDATE cliente SET nombre = ?, apellido = ?, telefono = ?, membresia = ?, correo = ? WHERE id = ?";

        try {
            PreparedStatement ps = conectar().prepareStatement(sql);
            ps.setString(1, pojo.getNombre());
            ps.setString(2, pojo.getApellido());
            ps.setString(3, pojo.getTelefono());
            ps.setString(4, pojo.getMembresia());
            ps.setString(5, pojo.getCorreo());
            ps.setInt(6, pojo.getId());
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println(e.getLocalizedMessage());
            System.out.println(e.getMessage());
        }
        return 0;
    }
}
