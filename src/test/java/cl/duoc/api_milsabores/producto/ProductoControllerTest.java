package cl.duoc.api_milsabores.producto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.support.IntegracionTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ProductoControllerTest extends IntegracionTest {

    private Categoria tortas;

    @BeforeEach
    void datos() {
        crearAdmin();
        crearCliente();
        tortas = crearCategoria("Tortas");
        crearProducto("TC001", 45000, tortas, true);
        crearProducto("TC002", 50000, tortas, false);
    }

    private String json(String codigo, int precio, String imagen) {
        return """
                {"codigo": "%s", "nombre": "Torta de Moka", "descripcion": "Bizcocho de café.",
                 "precio": %d, "stock": 10, "imagenUrl": "%s", "categoriaId": %d}
                """.formatted(codigo, precio, imagen, tortas.getId());
    }

    // ---------- Lectura ----------

    @Test
    void listarPublicoSoloMuestraActivos() throws Exception {
        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("TC001"))
                .andExpect(jsonPath("$[0].categoria.nombre").value("Tortas"));
    }

    @Test
    void verInactivosRequiereAdmin() throws Exception {
        mvc.perform(get("/api/productos").param("incluirInactivos", "true"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/productos").param("incluirInactivos", "true")
                        .header("Authorization", bearerCliente()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/productos").param("incluirInactivos", "true")
                        .header("Authorization", bearerAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void productoInactivoEsInvisibleSalvoParaAdmin() throws Exception {
        mvc.perform(get("/api/productos/TC002")).andExpect(status().isNotFound());
        mvc.perform(get("/api/productos/tc002").header("Authorization", bearerAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    // ---------- Escritura ----------

    @Test
    void clienteNoPuedeCrearProductos() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", bearerCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC003", 45000, "https://example.com/a.png")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreaProductoConCodigoEnMayusculas() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("tc003", 45000, "https://example.com/a.png")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("TC003"))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void crearValidaPrecioImagenYCodigoRepetido() throws Exception {
        String admin = bearerAdmin();
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC003", 0, "ftp://imagen")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precio").exists())
                .andExpect(jsonPath("$.errores.imagenUrl").exists());

        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC001", 1000, "https://example.com/a.png")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.codigo").exists());
    }

    @Test
    void crearRechazaPrecioConDecimales() throws Exception {
        String cuerpo = json("TC003", 1, "https://example.com/a.png").replace("\"precio\": 1,", "\"precio\": 10.5,");
        mvc.perform(post("/api/productos").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precio").value("El precio debe ser un número entero."));
    }

    @Test
    void crearConStockYStockCriticoCalculaStockBajo() throws Exception {
        String admin = bearerAdmin();
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC003", 1000, "https://example.com/a.png")
                                .replace("\"stock\": 10", "\"stock\": 3, \"stockCritico\": 5")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock").value(3))
                .andExpect(jsonPath("$.stockCritico").value(5))
                .andExpect(jsonPath("$.stockBajo").value(true));

        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC004", 1000, "https://example.com/a.png")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock").value(10))
                .andExpect(jsonPath("$.stockCritico").doesNotExist())
                .andExpect(jsonPath("$.stockBajo").value(false));
    }

    @Test
    void stockEsObligatorioNoNegativoYEntero() throws Exception {
        String admin = bearerAdmin();
        String base = json("TC003", 1000, "https://example.com/a.png");
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(base.replace("\"stock\": 10,", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.stock").value("El stock es obligatorio."));
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(base.replace("\"stock\": 10", "\"stock\": -1, \"stockCritico\": -2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.stock").value("El stock no puede ser negativo."))
                .andExpect(jsonPath("$.errores.stockCritico").value("El stock crítico no puede ser negativo."));
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(base.replace("\"stock\": 10", "\"stock\": 2.5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.stock").value("El stock debe ser un número entero."));
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(base.replace("\"stock\": 10", "\"stock\": 1, \"stockCritico\": 1.5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.stockCritico").value("El stock crítico debe ser un número entero."));
    }

    @Test
    void stockCriticoIgualAlStockCuentaComoBajo() throws Exception {
        mvc.perform(put("/api/productos/TC001").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC001", 45000, "https://example.com/a.png")
                                .replace("\"stock\": 10", "\"stock\": 0, \"stockCritico\": 0")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(0))
                .andExpect(jsonPath("$.stockBajo").value(true));
    }

    @Test
    void jsonMalformadoMantieneMensajeGenerico() throws Exception {
        mvc.perform(post("/api/productos").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la solicitud no es un JSON válido."));
    }

    @Test
    void categoriaInexistenteSeInformaComoErrorDeCampo() throws Exception {
        String admin = bearerAdmin();
        String cuerpo = json("TC003", 1000, "https://example.com/a.png")
                .replace("\"categoriaId\": " + tortas.getId(), "\"categoriaId\": 999999");
        mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.categoriaId").value("La categoría seleccionada no existe."));

        mvc.perform(put("/api/productos/TC001").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo.replace("TC003", "TC001")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.categoriaId").value("La categoría seleccionada no existe."));
    }

    @Test
    void editarNoPermiteCambiarElCodigo() throws Exception {
        String admin = bearerAdmin();
        mvc.perform(put("/api/productos/TC001").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC999", 1000, "https://example.com/a.png")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists());

        mvc.perform(put("/api/productos/TC001").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("TC001", 39990, "https://example.com/a.png")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(39990));
    }

    @Test
    void eliminarProductoSinPedidosLoBorra() throws Exception {
        mvc.perform(delete("/api/productos/TC001").header("Authorization", bearerAdmin()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/productos/TC001")).andExpect(status().isNotFound());
    }

    @Test
    void eliminarProductoConPedidosSoloLoDesactiva() throws Exception {
        mvc.perform(post("/api/pedidos").header("Authorization", bearerCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\": [{\"codigo\": \"TC001\", \"cantidad\": 1}]}"))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/productos/TC001").header("Authorization", bearerAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }
}
