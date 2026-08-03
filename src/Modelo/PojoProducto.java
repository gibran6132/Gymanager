package Modelo;

import java.math.BigDecimal;

public class PojoProducto {
    private final int idProducto;
    private final String nombre;
    private final String descripcion;
    private final BigDecimal precio;

    public PojoProducto(int idProducto, String nombre, String descripcion,
                        BigDecimal precio) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }
}
