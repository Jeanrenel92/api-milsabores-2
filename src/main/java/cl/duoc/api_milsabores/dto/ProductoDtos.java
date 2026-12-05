package cl.duoc.api_milsabores.dto;

import cl.duoc.api_milsabores.common.validation.Reglas;
import cl.duoc.api_milsabores.dto.CategoriaDtos.CategoriaResponse;
import cl.duoc.api_milsabores.model.Producto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class ProductoDtos {

    private ProductoDtos() {
    }

    @Schema(description = "Datos de un producto. Al editar, el código debe coincidir con el de la URL.")
    public record ProductoRequest(
            @Schema(example = "TC003") @NotBlank(message = "El código es obligatorio.")
            @Pattern(regexp = Reglas.CODIGO_PRODUCTO_REGEX,
                    message = "El código debe tener de 2 a 20 letras, números o guiones.") String codigo,
            @Schema(example = "Torta Cuadrada de Moka") @NotBlank(message = "El nombre es obligatorio.")
            @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.") String nombre,
            @Schema(example = "Bizcocho de café con crema moka.") @NotBlank(message = "La descripción es obligatoria.")
            @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.") String descripcion,
            @Schema(example = "45000", description = "Pesos chilenos, entero") @NotNull(message = "El precio es obligatorio.")
            @Positive(message = "El precio debe ser mayor que 0.")
            @Max(value = 10_000_000, message = "El precio no puede superar $10.000.000.") Integer precio,
            @Schema(example = "https://res.cloudinary.com/demo/image/upload/torta.png")
            @NotBlank(message = "La imagen es obligatoria.")
            @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres.")
            @Pattern(regexp = Reglas.URL_REGEX, message = "La imagen debe ser una URL http(s).") String imagenUrl,
            @Schema(example = "1") @NotNull(message = "Selecciona una categoría.") Long categoriaId,
            @Schema(example = "true", description = "Opcional; por defecto true") Boolean activo) {
    }

    public record ProductoResponse(
            String codigo,
            String nombre,
            String descripcion,
            Integer precio,
            String imagenUrl,
            boolean activo,
            CategoriaResponse categoria) {

        public static ProductoResponse from(Producto p) {
            return new ProductoResponse(p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                    p.getImagenUrl(), p.isActivo(), CategoriaResponse.from(p.getCategoria()));
        }
    }
}
