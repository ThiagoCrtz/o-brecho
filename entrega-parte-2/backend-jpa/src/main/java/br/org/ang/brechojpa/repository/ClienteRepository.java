package br.org.ang.brechojpa.repository;
import br.org.ang.brechojpa.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface ClienteRepository extends JpaRepository<Cliente,UUID> {
    boolean existsByTelefoneAndIdNot(String telefone, UUID id); boolean existsByEmailAndIdNot(String email, UUID id);
boolean existsByTelefone(String telefone); boolean existsByEmail(String email);
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Cliente c where c.id=:id") Optional<Cliente> lockById(@Param("id") UUID id);
}
