package jad.farmacy.Service;

import jad.farmacy.Entity.ClienteMayoreo;
import jad.farmacy.Repository.ClienteMayoreoRepository;
import jad.farmacy.configurations.GlobalResponse;
import jad.farmacy.dto.NewClienteMayoreo;
import jad.farmacy.dto.UpdateClienteMayoreo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteMayoreoService {
    private final ClienteMayoreoRepository clienteMayoreoRepository;

    public ClienteMayoreoService(ClienteMayoreoRepository clienteMayoreoRepository) {
        this.clienteMayoreoRepository = clienteMayoreoRepository;
    }

    public ResponseEntity<GlobalResponse> getAllClientesMayoreo() {
        List<ClienteMayoreo> clientes = new ArrayList<>();
        clienteMayoreoRepository.findAll().forEach(clientes::add);
        GlobalResponse apiResponse = new GlobalResponse(
                200,
                "Clientes Mayoreo Encontrados",
                "Lista de clientes de mayoreo obtenida exitosamente",
                clientes
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public ResponseEntity<GlobalResponse> getClienteMayoreoById(Long id) {
        Optional<ClienteMayoreo> cliente = clienteMayoreoRepository.findById(id);
        if (cliente.isPresent()) {
            GlobalResponse apiResponse = new GlobalResponse(
                    200,
                    "Cliente Mayoreo Encontrado",
                    "Cliente de mayoreo encontrado exitosamente",
                    cliente.get()
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } else {
            GlobalResponse apiResponse = new GlobalResponse(
                    404,
                    "Cliente Mayoreo no encontrado",
                    "No se encontró el cliente de mayoreo con ID: " + id,
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }

    public ResponseEntity<GlobalResponse> getClienteMayoreoByNit(String nit) {
        String cleanNit = nit != null ? nit.trim() : "";
        Optional<ClienteMayoreo> cliente = clienteMayoreoRepository.findFirstByNitIgnoreCase(cleanNit);
        if (cliente.isEmpty() && cleanNit.contains("-")) {
            cliente = clienteMayoreoRepository.findFirstByNitIgnoreCase(cleanNit.replace("-", ""));
        }
        if (cliente.isPresent()) {
            GlobalResponse apiResponse = new GlobalResponse(
                    200,
                    "Cliente Mayoreo Encontrado",
                    "Cliente de mayoreo encontrado exitosamente",
                    cliente.get()
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } else {
            GlobalResponse apiResponse = new GlobalResponse(
                    404,
                    "Cliente Mayoreo no encontrado",
                    "No se encontró cliente de mayoreo con NIT/CUI: " + cleanNit,
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }

    public ResponseEntity<GlobalResponse> addClienteMayoreo(NewClienteMayoreo newCliente) {
        String cleanNit = newCliente.getNit() != null ? newCliente.getNit().trim() : "";
        Optional<ClienteMayoreo> existing = clienteMayoreoRepository.findFirstByNitIgnoreCase(cleanNit);
        if (existing.isPresent()) {
            GlobalResponse apiResponse = new GlobalResponse(
                    400,
                    "NIT/CUI Duplicado",
                    "Ya existe un cliente de mayoreo registrado con el NIT/CUI: " + cleanNit,
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        ClienteMayoreo cliente = new ClienteMayoreo();
        cliente.setNit(cleanNit);
        cliente.setNombre(newCliente.getNombre() != null ? newCliente.getNombre().trim() : "");
        ClienteMayoreo saved = clienteMayoreoRepository.save(cliente);

        GlobalResponse apiResponse = new GlobalResponse(
                200,
                "Cliente Mayoreo Agregado",
                "Cliente de mayoreo agregado exitosamente",
                saved
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public ResponseEntity<GlobalResponse> updateClienteMayoreo(UpdateClienteMayoreo updateCliente) {
        if (updateCliente.getClienteMayoreoId() == null || updateCliente.getClienteMayoreoId() == 0) {
            GlobalResponse apiResponse = new GlobalResponse(
                    400,
                    "ID Inválido",
                    "El ID del cliente de mayoreo es inválido",
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        Optional<ClienteMayoreo> existingOpt = clienteMayoreoRepository.findById(updateCliente.getClienteMayoreoId());
        if (existingOpt.isEmpty()) {
            GlobalResponse apiResponse = new GlobalResponse(
                    404,
                    "Cliente Mayoreo no encontrado",
                    "No se encontró el cliente de mayoreo con ID: " + updateCliente.getClienteMayoreoId(),
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }

        String cleanNit = updateCliente.getNit() != null ? updateCliente.getNit().trim() : "";
        Optional<ClienteMayoreo> duplicateNit = clienteMayoreoRepository.findFirstByNitIgnoreCase(cleanNit);
        if (duplicateNit.isPresent() && !duplicateNit.get().getId().equals(updateCliente.getClienteMayoreoId())) {
            GlobalResponse apiResponse = new GlobalResponse(
                    400,
                    "NIT/CUI Duplicado",
                    "Ya existe otro cliente de mayoreo con el NIT/CUI: " + cleanNit,
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        ClienteMayoreo cliente = existingOpt.get();
        cliente.setNit(cleanNit);
        cliente.setNombre(updateCliente.getNombre() != null ? updateCliente.getNombre().trim() : "");
        ClienteMayoreo updated = clienteMayoreoRepository.save(cliente);

        GlobalResponse apiResponse = new GlobalResponse(
                200,
                "Cliente Mayoreo Actualizado",
                "Cliente de mayoreo actualizado exitosamente",
                updated
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    public ResponseEntity<GlobalResponse> deleteClienteMayoreoById(Long id) {
        if (clienteMayoreoRepository.existsById(id)) {
            clienteMayoreoRepository.deleteById(id);
            GlobalResponse apiResponse = new GlobalResponse(
                    200,
                    "Cliente Mayoreo Eliminado",
                    "Cliente de mayoreo eliminado exitosamente",
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } else {
            GlobalResponse apiResponse = new GlobalResponse(
                    404,
                    "Cliente Mayoreo no encontrado",
                    "No se encontró el cliente de mayoreo con ID: " + id,
                    null
            );
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }
}
