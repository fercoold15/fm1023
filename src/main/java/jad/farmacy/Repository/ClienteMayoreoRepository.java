package jad.farmacy.Repository;

import jad.farmacy.Entity.ClienteMayoreo;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ClienteMayoreoRepository extends CrudRepository<ClienteMayoreo, Long> {
    Optional<ClienteMayoreo> findFirstByNitIgnoreCase(String nit);
}
