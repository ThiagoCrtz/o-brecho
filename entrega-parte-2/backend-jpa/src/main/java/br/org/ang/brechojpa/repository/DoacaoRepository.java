package br.org.ang.brechojpa.repository;
import br.org.ang.brechojpa.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface DoacaoRepository extends JpaRepository<Doacao,UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select d from Doacao d where d.id=:id") Optional<Doacao> lockById(@Param("id") UUID id);
}
