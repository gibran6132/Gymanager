package Controlador;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;

public class CrudUsuario {

    private static final String TABLA = "cuenta_usuario";
    private static final int ITERACIONES = 120000;
    private static final int LONGITUD_CLAVE = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private String ultimoError = "";

    public boolean iniciarSesion(String nombre, char[] contrasena) {
        ultimoError = "";
        String sql = "SELECT contrasena_hash, contrasena_salt FROM " + TABLA + " " +
                "WHERE LOWER(nombre) = LOWER(?)";

        try (Connection con = Conexion.conectar()) {
            if (con == null) {
                ultimoError = "No se pudo conectar con la base de datos";
                return false;
            }
            crearTablaSiNoExiste(con);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nombre.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ultimoError = "Nombre o contraseña incorrectos";
                        return false;
                    }

                    byte[] salt = Base64.getDecoder().decode(rs.getString("contrasena_salt"));
                    byte[] esperado = Base64.getDecoder().decode(rs.getString("contrasena_hash"));
                    byte[] recibido = generarHash(contrasena, salt);
                    boolean coincide = MessageDigest.isEqual(esperado, recibido);
                    if (!coincide) {
                        ultimoError = "Nombre o contraseña incorrectos";
                    }
                    return coincide;
                }
            }
        } catch (Exception e) {
            ultimoError = mensajeSeguro(e);
            return false;
        }
    }

    public boolean registrar(String nombre, String apellido, String correo,
                             char[] contrasena) {
        ultimoError = "";
        String sql = "INSERT INTO " + TABLA + " " +
                "(nombre, apellido, correo, contrasena_hash, contrasena_salt) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.conectar()) {
            if (con == null) {
                ultimoError = "No se pudo conectar con la base de datos";
                return false;
            }
            crearTablaSiNoExiste(con);

            if (existe(con, "nombre", nombre)) {
                ultimoError = "Ya existe un usuario con ese nombre";
                return false;
            }
            if (existe(con, "correo", correo)) {
                ultimoError = "Ya existe una cuenta con ese correo";
                return false;
            }

            byte[] salt = new byte[16];
            ALEATORIO.nextBytes(salt);
            byte[] hash = generarHash(contrasena, salt);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nombre.trim());
                ps.setString(2, apellido.trim());
                ps.setString(3, correo.trim().toLowerCase());
                ps.setString(4, Base64.getEncoder().encodeToString(hash));
                ps.setString(5, Base64.getEncoder().encodeToString(salt));
                return ps.executeUpdate() == 1;
            }
        } catch (Exception e) {
            ultimoError = mensajeSeguro(e);
            return false;
        }
    }

    public String getUltimoError() {
        return ultimoError;
    }

    private void crearTablaSiNoExiste(Connection con) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLA + " (" +
                "id SERIAL PRIMARY KEY, " +
                "nombre VARCHAR(80) NOT NULL, " +
                "apellido VARCHAR(100) NOT NULL, " +
                "correo VARCHAR(160) NOT NULL, " +
                "contrasena_hash VARCHAR(255) NOT NULL, " +
                "contrasena_salt VARCHAR(255) NOT NULL, " +
                "fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (Statement st = con.createStatement()) {
            st.execute(sql);
            st.execute("CREATE UNIQUE INDEX IF NOT EXISTS cuenta_usuario_nombre_unico " +
                    "ON " + TABLA + " (LOWER(nombre))");
            st.execute("CREATE UNIQUE INDEX IF NOT EXISTS cuenta_usuario_correo_unico " +
                    "ON " + TABLA + " (LOWER(correo))");
        }
    }

    private boolean existe(Connection con, String columna, String valor)
            throws SQLException {
        String sql = "SELECT 1 FROM " + TABLA +
                " WHERE LOWER(" + columna + ") = LOWER(?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private byte[] generarHash(char[] contrasena, byte[] salt) throws Exception {
        PBEKeySpec especificacion =
                new PBEKeySpec(contrasena, salt, ITERACIONES, LONGITUD_CLAVE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();
        } finally {
            especificacion.clearPassword();
        }
    }

    private String mensajeSeguro(Exception e) {
        if (e instanceof SQLException &&
                "23505".equals(((SQLException) e).getSQLState())) {
            return "El nombre o correo ya se encuentra registrado";
        }
        String mensaje = e.getMessage();
        return mensaje == null || mensaje.trim().isEmpty()
                ? "Ocurrió un error al procesar la solicitud"
                : mensaje;
    }
}
