package cl.duoc.api_milsabores.model;

import java.util.Set;

/** Estados del pedido y las transiciones permitidas entre ellos. */
public enum EstadoPedido {
    PENDIENTE,
    PAGADO,
    ENTREGADO,
    CANCELADO;

    public boolean puedePasarA(EstadoPedido destino) {
        return switch (this) {
            case PENDIENTE -> Set.of(PAGADO, CANCELADO).contains(destino);
            case PAGADO -> destino == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}
