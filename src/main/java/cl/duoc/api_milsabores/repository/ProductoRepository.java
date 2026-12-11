package cl.duoc.api_milsabores.repository;

import cl.duoc.api_milsabores.model.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    /*
     * Estas dos consultas cambian el stock directo en la BD, sin pasar por la entidad.
     * No llamar a producto.setStock(...) en la misma transacción: al hacer flush,
     * Hibernate escribiría el valor viejo de la entidad y anularía el descuento.
     */

    /** Descuento atómico: solo actúa si alcanza el stock. Devuelve las filas afectadas (0 = no alcanzó). */
    @Modifying(flushAutomatically = true)
    @Query("update Producto p set p.stock = p.stock - :cantidad where p.codigo = :codigo and p.stock >= :cantidad")
    int descontarStock(@Param("codigo") String codigo, @Param("cantidad") int cantidad);

    @Modifying(flushAutomatically = true)
    @Query("update Producto p set p.stock = p.stock + :cantidad where p.codigo = :codigo")
    int reponerStock(@Param("codigo") String codigo, @Param("cantidad") int cantidad);

    /** Stock actual leído directo de la BD (no del contexto de persistencia). */
    @Query("select p.stock from Producto p where p.codigo = :codigo")
    Integer stockActual(@Param("codigo") String codigo);

    boolean existsByCategoriaId(Long categoriaId);
}
