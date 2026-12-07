package br.org.ang.brechojpa.repository;
import br.org.ang.brechojpa.domain.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface FuncionarioRepository extends JpaRepository<Funcionario,UUID> {
    long countByPerfilAndAtivoTrue(Perfil perfil);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select f from Funcionario f where f.id=:id") Optional<Funcionario> lockById(@Param("id") UUID id);
}
