package Modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PojoIngreso {
    private final String id;
    private final String tipo;
    private final String descripcion;
    private final Timestamp fecha;
    private final BigDecimal importe;

    public PojoIngreso(String id, String tipo, String descripcion,
                       Timestamp fecha, BigDecimal importe) {
        this.id = id;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.importe = importe;
    }

    public String getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public BigDecimal getImporte() {
        return importe;
    }
}
