package jad.farmacy.dto;

public class UpdateClienteMayoreo {
    private Long clienteMayoreoId;
    private String nit;
    private String nombre;

    public Long getClienteMayoreoId() {
        return clienteMayoreoId;
    }

    public void setClienteMayoreoId(Long clienteMayoreoId) {
        this.clienteMayoreoId = clienteMayoreoId;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
