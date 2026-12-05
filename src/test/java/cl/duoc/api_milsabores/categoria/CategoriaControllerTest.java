package cl.duoc.api_milsabores.categoria;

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

class CategoriaControllerTest extends IntegracionTest {

    private Categoria tortas;

    @BeforeEach
    void datos() {
        crearAdmin();
        crearCliente();
        tortas = crearCategoria("Tortas");
        crearCategoria("Galletas");
    }

    private static String json(String nombre) {
        return "{\"nombre\": \"" + nombre + "\"}";
    }

    @Test
    void listarEsPublicoYOrdenadoPorNombre() throws Exception {
        mvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Galletas"))
                .andExpect(jsonPath("$[1].nombre").value("Tortas"));
    }

    @Test
    void obtenerInexistenteDa404() throws Exception {
        mvc.perform(get("/api/categorias/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crearSinSesionDa401YComoClienteDa403() throws Exception {
        mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON).content(json("Postres")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/categorias").header("Authorization", bearerCliente())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Postres")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreaCategoria() throws Exception {
        mvc.perform(post("/api/categorias").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("  Postres  ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nombre").value("Postres"));
    }

    @Test
    void crearConNombreRepetidoOVacioFalla() throws Exception {
        String admin = bearerAdmin();
        mvc.perform(post("/api/categorias").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(json("TORTAS")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.nombre").exists());
        mvc.perform(post("/api/categorias").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(json(" ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    void adminEditaCategoria() throws Exception {
        mvc.perform(put("/api/categorias/" + tortas.getId()).header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(json("Tortas Especiales")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Tortas Especiales"));
    }

    @Test
    void eliminarCategoriaConProductosDa409YSinProductosDa204() throws Exception {
        crearProducto("TC001", 10000, tortas, true);
        String admin = bearerAdmin();

        mvc.perform(delete("/api/categorias/" + tortas.getId()).header("Authorization", admin))
                .andExpect(status().isConflict());

        Categoria vacia = crearCategoria("Vacía");
        mvc.perform(delete("/api/categorias/" + vacia.getId()).header("Authorization", admin))
                .andExpect(status().isNoContent());
    }
}
