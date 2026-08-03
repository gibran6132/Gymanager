package Controlador;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RespaldoBaseDatos {

    private static final String CARPETA_POSTGRES =
            "C:\\Program Files\\PostgreSQL\\17\\bin";

    private RespaldoBaseDatos() {
    }

    public static void respaldar(File destino) throws IOException, InterruptedException {
        List<String> comando = new ArrayList<>();
        comando.add(rutaHerramienta("pg_dump.exe"));
        comando.add("--format=custom");
        comando.add("--no-owner");
        comando.add("--no-privileges");
        comando.add("--host=" + Conexion.HOST);
        comando.add("--port=" + Conexion.PUERTO);
        comando.add("--username=" + Conexion.USUARIO);
        comando.add("--file=" + destino.getAbsolutePath());
        comando.add(Conexion.BASE_DATOS);

        ejecutar(comando);
    }

    public static void restaurar(File respaldo) throws IOException, InterruptedException {
        List<String> comando = new ArrayList<>();
        comando.add(rutaHerramienta("pg_restore.exe"));
        comando.add("--clean");
        comando.add("--if-exists");
        comando.add("--exit-on-error");
        comando.add("--single-transaction");
        comando.add("--no-owner");
        comando.add("--no-privileges");
        comando.add("--host=" + Conexion.HOST);
        comando.add("--port=" + Conexion.PUERTO);
        comando.add("--username=" + Conexion.USUARIO);
        comando.add("--dbname=" + Conexion.BASE_DATOS);
        comando.add(respaldo.getAbsolutePath());

        ejecutar(comando);
    }

    private static String rutaHerramienta(String nombre) throws IOException {
        File herramienta = new File(CARPETA_POSTGRES, nombre);
        if (!herramienta.isFile()) {
            throw new IOException("No se encontro " + nombre + " en " + CARPETA_POSTGRES);
        }
        return herramienta.getAbsolutePath();
    }

    private static void ejecutar(List<String> comando)
            throws IOException, InterruptedException {
        ProcessBuilder procesoBuilder = new ProcessBuilder(comando);
        procesoBuilder.redirectErrorStream(true);
        procesoBuilder.environment().put("PGPASSWORD", Conexion.PASSWORD);

        Process proceso = procesoBuilder.start();
        StringBuilder salida = new StringBuilder();

        try (BufferedReader lector = new BufferedReader(new InputStreamReader(
                proceso.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                salida.append(linea).append(System.lineSeparator());
            }
        }

        int codigo = proceso.waitFor();
        if (codigo != 0) {
            String detalle = salida.toString().trim();
            if (detalle.isEmpty()) {
                detalle = "La herramienta de PostgreSQL termino con codigo " + codigo;
            }
            throw new IOException(detalle);
        }
    }
}
