package cl.duoc.eft_cleanlab.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String direccion;

    public Cliente(String rut, String nombreCompleto, String telefono, String direccion) {
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setTelefono(telefono);
        this.setDireccion(direccion);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isEmpty())
            throw new IllegalArgumentException("El RUT es obligatorio");
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isEmpty())
            throw new IllegalArgumentException("El nombre es obligatorio");
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isEmpty())
            throw new IllegalArgumentException("El teléfono es obligatorio");
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isEmpty())
            throw new IllegalArgumentException("La dirección es obligatoria");
        this.direccion = direccion;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }

}
