package Modelo;

import java.math.BigDecimal;

public class PojoLineaPedido {
    private final PojoProducto producto;
    private int cantidad;

    public PojoLineaPedido(PojoProducto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public PojoProducto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getSubtotal() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }
}
