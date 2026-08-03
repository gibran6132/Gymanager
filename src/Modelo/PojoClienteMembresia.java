package Modelo;

import java.math.BigDecimal;
import java.sql.Date;

public class PojoClienteMembresia {

    private int idClienteMembresia;
    private int idCliente;
    private int idMembresia;
    private String cliente;
    private String membresia;
    private int duracionDias;
    private BigDecimal precio;
    private Date fechaInicio;
    private Date fechaFin;

    public PojoClienteMembresia(int idClienteMembresia, int idCliente, int idMembresia,
                                String cliente, String membresia, int duracionDias,
                                BigDecimal precio, Date fechaInicio, Date fechaFin) {
        this.idClienteMembresia = idClienteMembresia;
        this.idCliente = idCliente;
        this.idMembresia = idMembresia;
        this.cliente = cliente;
        this.membresia = membresia;
        this.duracionDias = duracionDias;
        this.precio = precio;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public int getIdClienteMembresia() {
        return idClienteMembresia;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public int getIdMembresia() {
        return idMembresia;
    }

    public String getCliente() {
        return cliente;
    }

    public String getMembresia() {
        return membresia;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }
}
