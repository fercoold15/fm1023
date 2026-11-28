package jad.farmacy.Entity;

import jakarta.persistence.*;

@Table(name = "CLIENTES_MAYOREO")
@Entity
public class ClienteMayoreo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CLIENTE_MAYOREO_ID", nullable = false)
    private Long id;

    @Column(name = "NIT", nullable = false)
    private String nit;

    @Column(name = "NOMBRE", nullable = false)
    private String nombre;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
