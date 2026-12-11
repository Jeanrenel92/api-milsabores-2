package cl.duoc.api_milsabores.service;

import cl.duoc.api_milsabores.common.error.ApiException;
import cl.duoc.api_milsabores.dto.ProductoDtos.ProductoRequest;
import cl.duoc.api_milsabores.dto.ProductoDtos.ProductoResponse;
import cl.duoc.api_milsabores.model.Producto;
import cl.duoc.api_milsabores.repository.DetallePedidoRepository;
import cl.duoc.api_milsabores.repository.ProductoRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaService categorias;
    private final DetallePedidoRepository detalles;

    public ProductoService(ProductoRepository productos, CategoriaService categorias,
            DetallePedidoRepository detalles) {
        this.productos = productos;
        this.categorias = categorias;
        this.detalles = detalles;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String q, Long categoriaId, boolean incluirInactivos) {
        String filtro = q == null || q.isBlank() ? null : q.trim();
        return productos.buscar(filtro, categoriaId, incluirInactivos).stream()
                .map(ProductoResponse::from).toList();
    }

    /** Inactivos solo visibles para ADMIN. */
    @Transactional(readOnly = true)
    public ProductoResponse obtener(String codigo, boolean esAdmin) {
        Producto p = buscar(codigo);
        if (!p.isActivo() && !esAdmin) {
            throw ApiException.noEncontrado("No existe el producto " + codigo + ".");
        }
        return ProductoResponse.from(p);
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest r) {
        String codigo = r.codigo().trim().toUpperCase(Locale.ROOT);
        if (productos.existsById(codigo)) {
            throw ApiException.conflicto("codigo", "Ya existe un producto con ese código.");
        }
        Producto p = new Producto(codigo);
        aplicar(p, r);
        return ProductoResponse.from(productos.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(String codigo, ProductoRequest r) {
        Producto p = buscar(codigo);
        if (!p.getCodigo().equalsIgnoreCase(r.codigo().trim())) {
            throw ApiException.campoInvalido("codigo", "El código de un producto no se puede modificar.");
        }
        aplicar(p, r);
        return ProductoResponse.from(p);
    }

    /** Si tiene pedidos se desactiva y se devuelve; si no, se borra. */
    @Transactional
    public Optional<ProductoResponse> eliminar(String codigo) {
        Producto p = buscar(codigo);
        if (detalles.existsByProductoCodigo(p.getCodigo())) {
            p.setActivo(false);
            return Optional.of(ProductoResponse.from(p));
        }
        productos.delete(p);
        return Optional.empty();
    }

    private void aplicar(Producto p, ProductoRequest r) {
        p.setNombre(r.nombre().trim());
        p.setDescripcion(r.descripcion().trim());
        p.setPrecio(r.precio());
        p.setImagenUrl(r.imagenUrl().trim());
        p.setStock(r.stock());
        p.setStockCritico(r.stockCritico());
        p.setCategoria(categorias.buscarOpcional(r.categoriaId()).orElseThrow(
                () -> ApiException.campoInvalido("categoriaId", "La categoría seleccionada no existe.")));
        if (r.activo() != null) {
            p.setActivo(r.activo());
        }
    }

    private Producto buscar(String codigo) {
        return productos.findById(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> ApiException.noEncontrado("No existe el producto " + codigo + "."));
    }
}
