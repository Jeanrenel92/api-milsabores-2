package cl.duoc.api_milsabores.dto;

import cl.duoc.api_milsabores.model.DetallePedido;
import cl.duoc.api_milsabores.model.EstadoPedido;
import cl.duoc.api_milsabores.model.Pedido;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class PedidoDtos {

    private PedidoDtos() {
    }

    @Schema(description = "Carrito a pagar. Solo se envían códigos y cantidades: los precios los pone el servidor.")
    public record PedidoRequest(
            @NotEmpty(message = "El pedido debe tener al menos un producto.")
            @Size(max = 50, message = "El pedido no puede tener más de 50 productos distintos.")
            List<@Valid ItemPedidoRequest> items) {
    }

    public record ItemPedidoRequest(
            @Schema(example = "TC001") @NotBlank(message = "El código del producto es obligatorio.") String codigo,
            @Schema(example = "2") @NotNull(message = "La cantidad es obligatoria.")
            @Min(value = 1, message = "La cantidad mínima es 1.")
            @Max(value = 99, message = "La cantidad máxima es 99.") Integer cantidad) {
    }

    public record CambioEstadoRequest(
            @Schema(example = "PAGADO") @NotNull(message = "El estado es obligatorio.") EstadoPedido estado) {
    }

    public record DetalleResponse(String codigo, String nombre, int cantidad, int precioUnitario, int subtotal) {
        public static DetalleResponse from(DetallePedido d) {
            return new DetalleResponse(d.getProducto().getCodigo(), d.getProducto().getNombre(),
                    d.getCantidad(), d.getPrecioUnitario(), d.subtotal());
        }
    }

    public record ClienteResumen(Long id, String nombre, String correo) {
    }

    public record PedidoResponse(
            Long id,
            Instant fecha,
            EstadoPedido estado,
            int subtotal,
            @Schema(description = "10 % de bienvenida en el primer pedido") int descuento,
            int total,
            ClienteResumen cliente,
            List<DetalleResponse> detalles) {

        public static PedidoResponse from(Pedido p) {
            var u = p.getUsuario();
            return new PedidoResponse(p.getId(), p.getFecha(), p.getEstado(), p.getSubtotal(), p.getDescuento(),
                    p.getTotal(), new ClienteResumen(u.getId(), u.getNombre() + " " + u.getApellidos(), u.getCorreo()),
                    p.getDetalles().stream().map(DetalleResponse::from).toList());
        }
    }
}
