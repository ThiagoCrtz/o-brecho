package br.org.ang.brechojpa.repository;
import br.org.ang.brechojpa.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface VendaRepository extends JpaRepository<Venda,UUID> {
    List<Venda> findByClienteId(UUID id);
}
