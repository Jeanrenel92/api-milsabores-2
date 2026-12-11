package cl.duoc.api_milsabores.controller;

import cl.duoc.api_milsabores.dto.PedidoDtos.CambioEstadoRequest;
import cl.duoc.api_milsabores.dto.PedidoDtos.PedidoRequest;
import cl.duoc.api_milsabores.dto.PedidoDtos.PedidoResponse;
import cl.duoc.api_milsabores.model.EstadoPedido;
import cl.duoc.api_milsabores.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Compra desde el carrito y gestión de pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Crear pedido", description = "Convierte el carrito en un pedido. El servidor calcula "
            + "precios, subtotal, 10 % de descuento en el primer pedido y total.")
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        PedidoResponse creado = service.crear(usuarioId(jwt), request);
        return ResponseEntity.created(URI.create("/api/pedidos/" + creado.id())).body(creado);
    }

    @GetMapping("/mios")
    @Operation(summary = "Mis pedidos", description = "Pedidos del usuario de la sesión, del más reciente al más antiguo.")
    public List<PedidoResponse> mios(@AuthenticationPrincipal Jwt jwt) {
        return service.delUsuario(usuarioId(jwt));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Todos los pedidos", description = "Filtro opcional por estado. Solo ADMIN o VENDEDOR.")
    public List<PedidoResponse> todos(@RequestParam(required = false) EstadoPedido estado) {
        return service.todos(estado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un pedido", description = "Un cliente solo puede ver sus propios pedidos; ADMIN y VENDEDOR ven cualquiera.")
    public PedidoResponse obtener(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.obtener(id, usuarioId(jwt), esPersonal(jwt));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar estado", description = "PENDIENTE → PAGADO → ENTREGADO, o PENDIENTE → CANCELADO. Solo ADMIN.")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        return service.cambiarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cancelar pedido", description = "Solo pedidos PENDIENTES. El pedido queda guardado como CANCELADO. Solo ADMIN.")
    public PedidoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    private static boolean esPersonal(Jwt jwt) {
        String rol = jwt.getClaimAsString("rol");
        return "ADMIN".equals(rol) || "VENDEDOR".equals(rol);
    }

    private static Long usuarioId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
