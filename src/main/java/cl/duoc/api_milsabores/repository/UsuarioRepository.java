package cl.duoc.api_milsabores.repository;

import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByRun(String run);

    boolean existsByCorreoAndIdNot(String correo, Long id);

    boolean existsByRunAndIdNot(String run, Long id);

    long countByRol(Rol rol);

    @Query("""
            select u from Usuario u
            where :q is null
               or lower(u.run) like lower(concat('%', :q, '%'))
               or lower(u.nombre) like lower(concat('%', :q, '%'))
               or lower(u.apellidos) like lower(concat('%', :q, '%'))
               or lower(u.correo) like lower(concat('%', :q, '%'))
            order by u.id
            """)
    List<Usuario> buscar(@Param("q") String q);
}
