package br.org.ang.brechojpa.repository;
import br.org.ang.brechojpa.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface ProdutoRepository extends JpaRepository<Produto,UUID> {
    List<Produto> findByDoacaoId(UUID id); List<Produto> findByCategoriaId(UUID id); List<Produto> findByStatus(StatusProduto status);
boolean existsByDoacaoId(UUID id); boolean existsByCategoriaId(UUID id);
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Produto p where p.id=:id") Optional<Produto> lockById(@Param("id") UUID id);
}
