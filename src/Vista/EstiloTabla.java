package Vista;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Font;

public class EstiloTabla {

    public static void aplicar(JTable tabla) {
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(22);
        tabla.setGridColor(new Color(210, 210, 210));
        tabla.setShowVerticalLines(false);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabla.setIntercellSpacing(new java.awt.Dimension(0, 1));

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        encabezado.setBackground(new Color(235, 235, 235));
        encabezado.setForeground(Color.BLACK);
        encabezado.setReorderingAllowed(false);
    }
}
