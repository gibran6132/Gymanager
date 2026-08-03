package Controlador;

import Modelo.PojoCliente;
import javax.swing.*;

public class Proceso {

    public static void main(String[] args) {
        CrudRegistro cv = new CrudRegistro();
        PojoCliente pv = new PojoCliente(0,"", "Mensual","5561388744","Gibran","Ozuna");
        int fila = cv.almacenar(pv);
        if (fila==1){
            JOptionPane.showMessageDialog(null,"Registrado");
        }else {
            JOptionPane.showMessageDialog(null,"ERROR, No registrado");
        }
    }
}