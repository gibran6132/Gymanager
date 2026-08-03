package Controlador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

    public class Conexion {

        static final String HOST = "localhost";
        static final String PUERTO = "5432";
        static final String BASE_DATOS = "gym";
        static final String USUARIO = "postgres";
        static final String PASSWORD = "root";
        private static final String URL =
                "jdbc:postgresql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS;

        public static Connection conectar() {
            try {
                Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD);
                System.out.println("✅ Conectado a PostgreSQL");
                return con;
            } catch (SQLException e) {
                System.out.println("❌ Error de conexión");
                e.printStackTrace();
                return null;
            }
        }
    }
