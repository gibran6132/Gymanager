package Modelo;

public class PojoCliente {

    private String nombre;
    private String apellido;
    private String telefono;
    private String correo;
    private String membresia;
    private int id;

    public PojoCliente(int id,String correo, String membresia, String telefono, String nombre, String apellido) {
        this.id = id;
        this.correo = correo;
        this.membresia = membresia;
        this.telefono = telefono;
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getMembresia() {
        return membresia;
    }

    public void setMembresia(String membresia) {
        this.membresia = membresia;
    }
}