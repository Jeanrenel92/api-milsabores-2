package cl.duoc.api_milsabores.repository;

import cl.duoc.api_milsabores.model.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, String> {

    @Query("""
            select p from Producto p
            where (:incluirInactivos = true or p.activo = true)
              and (:categoriaId is null or p.categoria.id = :categoriaId)
              and (:q is null
                   or lower(p.nombre) like lower(concat('%', :q, '%'))
                   or lower(p.codigo) like lower(concat('%', :q, '%'))
                   or lower(p.descripcion) like lower(concat('%', :q, '%')))
            order by p.codigo
            """)
    List<Producto> buscar(@Param("q") String q,
            @Param("categoriaId") Long categoriaId,
            @Param("incluirInactivos") boolean incluirInactivos);

    boolean existsByCategoriaId(Long categoriaId);
}
