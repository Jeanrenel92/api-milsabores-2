package cl.duoc.api_milsabores.service;

import cl.duoc.api_milsabores.common.error.ApiException;
import cl.duoc.api_milsabores.dto.PedidoDtos.ItemPedidoRequest;
import cl.duoc.api_milsabores.dto.PedidoDtos.PedidoRequest;
import cl.duoc.api_milsabores.dto.PedidoDtos.PedidoResponse;
import cl.duoc.api_milsabores.model.DetallePedido;
import cl.duoc.api_milsabores.model.EstadoPedido;
import cl.duoc.api_milsabores.model.Pedido;
import cl.duoc.api_milsabores.model.Producto;
import cl.duoc.api_milsabores.model.Usuario;
import cl.duoc.api_milsabores.repository.PedidoRepository;
import cl.duoc.api_milsabores.repository.ProductoRepository;
import cl.duoc.api_milsabores.repository.UsuarioRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Pedidos: precios desde la BD, 10 % de descuento en el primer pedido y control de stock. */
@Service
public class PedidoService {

    private static final int DESCUENTO_BIENVENIDA_PORCENTAJE = 10;
    private static final int MAX_CANTIDAD = 99;

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos, UsuarioRepository usuarios) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional
    public PedidoResponse crear(Long usuarioId, PedidoRequest request) {
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> ApiException.noAutenticado("La sesión no es válida."));

        // Agrupa productos repetidos.
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (ItemPedidoRequest item : request.items()) {
            cantidades.merge(item.codigo().trim().toUpperCase(Locale.ROOT), item.cantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido(usuario);
        cantidades.forEach((codigo, cantidad) -> {
            if (cantidad > MAX_CANTIDAD) {
                throw ApiException.campoInvalido("items", "La cantidad máxima por producto es " + MAX_CANTIDAD + ".");
            }
            Producto producto = productos.findById(codigo)
                    .filter(Producto::isActivo)
                    .orElseThrow(() -> ApiException.campoInvalido("items",
                            "El producto " + codigo + " no existe o no está disponible."));
            // UPDATE condicional: seguro ante pedidos simultáneos; si falla, la transacción deshace todo.
            if (productos.descontarStock(codigo, cantidad) == 0) {
                throw ApiException.campoInvalido("items", "No hay stock suficiente de " + producto.getNombre()
                        + " (disponible: " + productos.stockActual(codigo) + ").");
            }
            pedido.agregarDetalle(new DetallePedido(producto, cantidad));
        });

        int subtotal = pedido.getDetalles().stream().mapToInt(DetallePedido::subtotal).sum();
        boolean esPrimerPedido = !pedidos.existsByUsuarioIdAndEstadoNot(usuarioId, EstadoPedido.CANCELADO);
        int descuento = esPrimerPedido ? Math.round(subtotal * DESCUENTO_BIENVENIDA_PORCENTAJE / 100f) : 0;

        pedido.setSubtotal(subtotal);
        pedido.setDescuento(descuento);
        pedido.setTotal(subtotal - descuento);
        return PedidoResponse.from(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> delUsuario(Long usuarioId) {
        return pedidos.findByUsuarioIdOrderByFechaDesc(usuarioId).stream().map(PedidoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> todos(EstadoPedido estado) {
        List<Pedido> lista = estado == null
                ? pedidos.findAllByOrderByFechaDesc()
                : pedidos.findByEstadoOrderByFechaDesc(estado);
        return lista.stream().map(PedidoResponse::from).toList();
    }

    /** Un cliente solo ve sus pedidos; ADMIN y VENDEDOR ven cualquiera. */
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, Long actorId, boolean veTodos) {
        Pedido pedido = buscar(id);
        if (!veTodos && !pedido.getUsuario().getId().equals(actorId)) {
            throw ApiException.noEncontrado("No existe el pedido " + id + ".");
        }
        return PedidoResponse.from(pedido);
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido nuevo) {
        Pedido pedido = buscar(id);
        if (!pedido.getEstado().puedePasarA(nuevo)) {
            throw ApiException.solicitudInvalida(
                    "No se puede pasar un pedido de " + pedido.getEstado() + " a " + nuevo + ".");
        }
        pedido.setEstado(nuevo);
        if (nuevo == EstadoPedido.CANCELADO) {
            // Solo se llega desde PENDIENTE (ver puedePasarA), así que el stock se devuelve una vez.
            pedido.getDetalles().forEach(d -> productos.reponerStock(d.getProducto().getCodigo(), d.getCantidad()));
        }
        return PedidoResponse.from(pedido);
    }

    @Transactional
    public PedidoResponse cancelar(Long id) {
        return cambiarEstado(id, EstadoPedido.CANCELADO);
    }

    private Pedido buscar(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el pedido " + id + "."));
    }
}
