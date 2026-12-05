package cl.duoc.api_milsabores.dto;

import cl.duoc.api_milsabores.model.Categoria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CategoriaDtos {

    private CategoriaDtos() {
    }

    public record CategoriaRequest(
            @Schema(example = "Tortas Especiales") @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 60, message = "El nombre no puede superar los 60 caracteres.") String nombre) {
    }

    public record CategoriaResponse(Long id, String nombre) {
        public static CategoriaResponse from(Categoria c) {
            return new CategoriaResponse(c.getId(), c.getNombre());
        }
    }
}
