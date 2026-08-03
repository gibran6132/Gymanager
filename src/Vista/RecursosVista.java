package Vista;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

final class RecursosVista {

    private RecursosVista() {
    }

    static BufferedImage cargarImagen(String nombre) {
        try {
            URL recurso = RecursosVista.class.getResource("/imagenes/" + nombre);
            if (recurso != null) {
                return ImageIO.read(recurso);
            }

            // Permite ejecutar directamente desde el proyecto durante desarrollo.
            File archivo = new File("src/imagenes", nombre);
            if (archivo.isFile()) {
                return ImageIO.read(archivo);
            }
        } catch (IOException e) {
            System.out.println(
                    "No se pudo cargar " + nombre + ": " + e.getMessage());
        }
        return null;
    }

    static ImageIcon cargarIcono(String nombre, int ancho, int alto) {
        BufferedImage imagen = cargarImagen(nombre);
        if (imagen == null) {
            return null;
        }

        Image escalada = imagen.getScaledInstance(
                ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(escalada);
    }

    static void mostrarAyuda(Component padre) {
        String preguntas = "<html><body style='width: 440px'>" +
                "<h2>Preguntas frecuentes</h2>" +
                "<b>1. ¿Cómo registro un cliente?</b><br>" +
                "Abra <b>Registro clientes</b>, capture nombre, apellido, teléfono y correo, " +
                "seleccione una membresía y presione <b>Registrar</b>.<br><br>" +
                "<b>2. ¿Cómo asigno o administro una membresía?</b><br>" +
                "Puede elegir la membresía al registrar al cliente. Para asignarla, consultar " +
                "su vigencia o modificarla, abra <b>Membresías</b> en el menú.<br><br>" +
                "<b>3. ¿Cómo modifico o elimino un cliente?</b><br>" +
                "En <b>Registro clientes</b>, seleccione una persona en la tabla. Cambie sus " +
                "datos y presione <b>Modificar</b>, o presione <b>Eliminar</b> y confirme." +
                "</body></html>";

        JOptionPane.showMessageDialog(
                padre,
                preguntas,
                "Ayuda - GYMANAGER",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
