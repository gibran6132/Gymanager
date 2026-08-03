package Controlador;

import Modelo.PojoIngreso;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReporteVentasPdf {

    private static final int FILAS_POR_PAGINA = 30;
    private static final Locale ESPANOL_MEXICO =
            Locale.forLanguageTag("es-MX");

    private ReporteVentasPdf() {
    }

    public static void generar(File destino,
                               List<PojoIngreso> ventas,
                               YearMonth periodo) throws IOException {
        int paginas = Math.max(1,
                (ventas.size() + FILAS_POR_PAGINA - 1) / FILAS_POR_PAGINA);
        int objetoFuente = 3 + paginas * 2;
        List<byte[]> objetos = new ArrayList<>();

        objetos.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));

        StringBuilder hijos = new StringBuilder();
        for (int pagina = 0; pagina < paginas; pagina++) {
            hijos.append(3 + pagina).append(" 0 R ");
        }
        objetos.add(bytes("<< /Type /Pages /Kids [" + hijos +
                "] /Count " + paginas + " >>"));

        for (int pagina = 0; pagina < paginas; pagina++) {
            int objetoContenido = 3 + paginas + pagina;
            objetos.add(bytes(
                    "<< /Type /Page /Parent 2 0 R " +
                            "/MediaBox [0 0 595 842] " +
                            "/Resources << /Font << /F1 " + objetoFuente +
                            " 0 R >> >> " +
                            "/Contents " + objetoContenido + " 0 R >>"
            ));
        }

        BigDecimal total = calcularTotal(ventas);
        for (int pagina = 0; pagina < paginas; pagina++) {
            String contenido = crearContenidoPagina(
                    ventas, periodo, total, pagina, paginas);
            byte[] datosContenido = bytes(contenido);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            escribir(stream, "<< /Length " + datosContenido.length +
                    " >>\nstream\n");
            stream.write(datosContenido);
            escribir(stream, "\nendstream");
            objetos.add(stream.toByteArray());
        }

        objetos.add(bytes(
                "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica " +
                        "/Encoding /WinAnsiEncoding >>"
        ));

        escribirPdf(destino, objetos);
    }

    private static String crearContenidoPagina(
            List<PojoIngreso> ventas,
            YearMonth periodo,
            BigDecimal total,
            int pagina,
            int totalPaginas) {
        StringBuilder pdf = new StringBuilder();
        String mes = periodo.getMonth()
                .getDisplayName(TextStyle.FULL, ESPANOL_MEXICO);
        mes = Character.toUpperCase(mes.charAt(0)) + mes.substring(1);

        pdf.append("0.035 0.220 0.420 rg\n");
        pdf.append("35 780 525 35 re f\n");
        texto(pdf, 48, 792, 17, "1 1 1 rg",
                "GYMANAGER - REPORTE DE INGRESOS");
        texto(pdf, 38, 752, 11, "0.08 0.18 0.30 rg",
                "Periodo: " + mes + " " + periodo.getYear());
        texto(pdf, 430, 752, 9, "0.25 0.25 0.25 rg",
                "Pagina " + (pagina + 1) + " de " + totalPaginas);

        pdf.append("1 0.47 0 rg\n");
        pdf.append("35 710 525 23 re f\n");
        texto(pdf, 42, 717, 9, "1 1 1 rg", "ID");
        texto(pdf, 90, 717, 9, "1 1 1 rg", "Tipo");
        texto(pdf, 175, 717, 9, "1 1 1 rg", "Descripcion");
        texto(pdf, 420, 717, 9, "1 1 1 rg", "Fecha");
        texto(pdf, 510, 717, 9, "1 1 1 rg", "Importe");

        int inicio = pagina * FILAS_POR_PAGINA;
        int fin = Math.min(inicio + FILAS_POR_PAGINA, ventas.size());
        int y = 690;

        if (inicio == fin) {
            texto(pdf, 42, y, 10, "0.25 0.25 0.25 rg",
                    "No hay pagos registrados durante este mes.");
        } else {
            for (int i = inicio; i < fin; i++) {
                PojoIngreso venta = ventas.get(i);
                if ((i - inicio) % 2 == 0) {
                    pdf.append("0.95 0.97 0.99 rg\n");
                    pdf.append("35 ").append(y - 5).append(" 525 18 re f\n");
                }
                texto(pdf, 42, y, 8, "0.12 0.12 0.12 rg",
                        venta.getId());
                texto(pdf, 90, y, 8, "0.12 0.12 0.12 rg",
                        recortar(venta.getTipo(), 12));
                texto(pdf, 175, y, 8, "0.12 0.12 0.12 rg",
                        recortar(venta.getDescripcion(), 38));
                texto(pdf, 420, y, 8, "0.12 0.12 0.12 rg",
                        String.valueOf(venta.getFecha()).substring(0, 10));
                texto(pdf, 510, y, 8, "0.12 0.12 0.12 rg",
                        "$" + venta.getImporte());
                y -= 19;
            }
        }

        if (pagina == totalPaginas - 1) {
            pdf.append("0.035 0.220 0.420 rg\n");
            pdf.append("355 70 205 32 re f\n");
            texto(pdf, 370, 81, 12, "1 1 1 rg",
                    "TOTAL DEL MES: $" + total);
        }

        String generado = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        texto(pdf, 35, 40, 8, "0.40 0.40 0.40 rg",
                "Generado por GYMANAGER el " + generado);
        return pdf.toString();
    }

    private static void texto(StringBuilder pdf, int x, int y,
                              int tamano, String color, String texto) {
        pdf.append("BT /F1 ").append(tamano).append(" Tf ")
                .append(color).append(" 1 0 0 1 ")
                .append(x).append(' ').append(y)
                .append(" Tm (").append(escapar(texto))
                .append(") Tj ET\n");
    }

    private static BigDecimal calcularTotal(List<PojoIngreso> ventas) {
        BigDecimal total = BigDecimal.ZERO;
        for (PojoIngreso venta : ventas) {
            if (venta.getImporte() != null) {
                total = total.add(venta.getImporte());
            }
        }
        return total;
    }

    private static String recortar(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, Math.max(0, maximo - 3)) + "...";
    }

    private static String escapar(String texto) {
        StringBuilder resultado = new StringBuilder();
        for (char caracter : texto.toCharArray()) {
            char seguro = caracter <= 255 ? caracter : '?';
            if (seguro == '\\' || seguro == '(' || seguro == ')') {
                resultado.append('\\');
            }
            resultado.append(seguro);
        }
        return resultado.toString();
    }

    private static void escribirPdf(File destino, List<byte[]> objetos)
            throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        escribir(pdf, "%PDF-1.4\n");
        pdf.write(new byte[]{'%', (byte) 0xE2, (byte) 0xE3,
                (byte) 0xCF, (byte) 0xD3, '\n'});

        List<Integer> posiciones = new ArrayList<>();
        posiciones.add(0);

        for (int i = 0; i < objetos.size(); i++) {
            posiciones.add(pdf.size());
            escribir(pdf, (i + 1) + " 0 obj\n");
            pdf.write(objetos.get(i));
            escribir(pdf, "\nendobj\n");
        }

        int inicioXref = pdf.size();
        escribir(pdf, "xref\n0 " + (objetos.size() + 1) + "\n");
        escribir(pdf, "0000000000 65535 f \n");
        for (int i = 1; i < posiciones.size(); i++) {
            escribir(pdf, String.format("%010d 00000 n \n", posiciones.get(i)));
        }
        escribir(pdf, "trailer\n<< /Size " + (objetos.size() + 1) +
                " /Root 1 0 R >>\nstartxref\n" + inicioXref + "\n%%EOF\n");

        try (FileOutputStream archivo = new FileOutputStream(destino)) {
            pdf.writeTo(archivo);
        }
    }

    private static byte[] bytes(String texto) {
        return texto.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static void escribir(ByteArrayOutputStream salida, String texto)
            throws IOException {
        salida.write(bytes(texto));
    }
}
