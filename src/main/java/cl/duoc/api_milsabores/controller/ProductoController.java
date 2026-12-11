package cl.duoc.api_milsabores.controller;

import cl.duoc.api_milsabores.common.error.ApiException;
import cl.duoc.api_milsabores.dto.ProductoDtos.ProductoRequest;
import cl.duoc.api_milsabores.dto.ProductoDtos.ProductoResponse;
import cl.duoc.api_milsabores.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catálogo: lectura pública; creación, edición y eliminación solo ADMIN")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Sin sesión muestra solo productos activos. "
            + "incluirInactivos=true requiere ADMIN o VENDEDOR.")
    public List<ProductoResponse> listar(
            @Parameter(description = "Texto en nombre, código o descripción") @RequestParam(required = false) String q,
            @Parameter(description = "Id de categoría") @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            Authentication auth) {
        if (incluirInactivos && !puedeVerInactivos(auth)) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Solo un administrador o vendedor puede ver productos inactivos.");
        }
        return service.listar(q, categoriaId, incluirInactivos);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Obtener un producto")
    public ProductoResponse obtener(@PathVariable String codigo, Authentication auth) {
        return service.obtener(codigo, puedeVerInactivos(auth));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear producto")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/productos/" + creado.codigo())).body(creado);
    }

    @PutMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Editar producto", description = "El código no se puede cambiar.")
    public ProductoResponse actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(codigo, request);
    }

    @DeleteMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar producto")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "200", description = "El producto tenía pedidos: se desactivó en lugar de borrarse")
    public ResponseEntity<ProductoResponse> eliminar(@PathVariable String codigo) {
        return service.eliminar(codigo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    private static boolean puedeVerInactivos(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_VENDEDOR".equals(a.getAuthority()));
    }
}
