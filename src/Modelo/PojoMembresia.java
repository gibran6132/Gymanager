package Modelo;

import java.math.BigDecimal;

public class PojoMembresia {

    private int idMembresia;
    private String nombre;
    private int duracionDias;
    private BigDecimal precio;

    public PojoMembresia(int idMembresia, String nombre, int duracionDias, BigDecimal precio) {
        this.idMembresia = idMembresia;
        this.nombre = nombre;
        this.duracionDias = duracionDias;
        this.precio = precio;
    }

    public int getIdMembresia() {
        return idMembresia;
    }

    public void setIdMembresia(int idMembresia) {
        this.idMembresia = idMembresia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public void setDuracionDias(int duracionDias) {
        this.duracionDias = duracionDias;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}
