package cl.duoc.api_milsabores.service;

import cl.duoc.api_milsabores.common.error.ApiException;
import cl.duoc.api_milsabores.dto.CategoriaDtos.CategoriaRequest;
import cl.duoc.api_milsabores.dto.CategoriaDtos.CategoriaResponse;
import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.repository.CategoriaRepository;
import cl.duoc.api_milsabores.repository.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categorias.findAllByOrderByNombreAsc().stream().map(CategoriaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.from(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw ApiException.conflicto("nombre", "Ya existe una categoría con ese nombre.");
        }
        return CategoriaResponse.from(categorias.save(new Categoria(nombre)));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        String nombre = request.nombre().trim();
        if (categorias.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw ApiException.conflicto("nombre", "Ya existe una categoría con ese nombre.");
        }
        categoria.setNombre(nombre);
        return CategoriaResponse.from(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw ApiException.conflicto("La categoría tiene productos asociados y no se puede eliminar.");
        }
        categorias.delete(categoria);
    }

    public java.util.Optional<Categoria> buscarOpcional(Long id) {
        return categorias.findById(id);
    }

    public Categoria buscar(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe la categoría " + id + "."));
    }
}
