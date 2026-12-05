package cl.duoc.api_milsabores.repository;

import cl.duoc.api_milsabores.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    boolean existsByProductoCodigo(String codigo);
}
