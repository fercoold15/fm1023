package jad.farmacy.controller;

import jad.farmacy.Service.ClienteMayoreoService;
import jad.farmacy.configurations.GlobalResponse;
import jad.farmacy.dto.NewClienteMayoreo;
import jad.farmacy.dto.UpdateClienteMayoreo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes-mayoreo")
public class ClienteMayoreoController {
    private final ClienteMayoreoService clienteMayoreoService;

    public ClienteMayoreoController(ClienteMayoreoService clienteMayoreoService) {
        this.clienteMayoreoService = clienteMayoreoService;
    }

    @GetMapping
    public ResponseEntity<GlobalResponse> getAllClientesMayoreo() {
        return clienteMayoreoService.getAllClientesMayoreo();
    }

    @GetMapping("/{id}")
    public ResponseEntity<GlobalResponse> getClienteMayoreoById(@PathVariable Long id) {
        return clienteMayoreoService.getClienteMayoreoById(id);
    }

    @GetMapping("/byNit/{nit}")
    public ResponseEntity<GlobalResponse> getClienteMayoreoByNit(@PathVariable String nit) {
        return clienteMayoreoService.getClienteMayoreoByNit(nit);
    }

    @PostMapping
    public ResponseEntity<GlobalResponse> addClienteMayoreo(@RequestBody NewClienteMayoreo newClienteMayoreo) {
        return clienteMayoreoService.addClienteMayoreo(newClienteMayoreo);
    }

    @PutMapping
    public ResponseEntity<GlobalResponse> updateClienteMayoreo(@RequestBody UpdateClienteMayoreo updateClienteMayoreo) {
        return clienteMayoreoService.updateClienteMayoreo(updateClienteMayoreo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<GlobalResponse> deleteClienteMayoreoById(@PathVariable Long id) {
        return clienteMayoreoService.deleteClienteMayoreoById(id);
    }
}
