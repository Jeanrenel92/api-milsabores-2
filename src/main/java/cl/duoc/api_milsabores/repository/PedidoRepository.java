package cl.duoc.api_milsabores.repository;

import cl.duoc.api_milsabores.model.EstadoPedido;
import cl.duoc.api_milsabores.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"detalles", "usuario"})
    List<Pedido> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"detalles", "usuario"})
    List<Pedido> findAllByOrderByFechaDesc();

    @EntityGraph(attributePaths = {"detalles", "usuario"})
    List<Pedido> findByEstadoOrderByFechaDesc(EstadoPedido estado);

    boolean existsByUsuarioIdAndEstadoNot(Long usuarioId, EstadoPedido estado);

    boolean existsByUsuarioId(Long usuarioId);
}
