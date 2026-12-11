package cl.duoc.api_milsabores.seguridad;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.support.IntegracionTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Matriz de acceso del rol VENDEDOR: solo lectura de productos (con inactivos) y pedidos. */
class AccesoVendedorTest extends IntegracionTest {

    private String idPedido;

    @BeforeEach
    void datos() throws Exception {
        crearAdmin();
        crearVendedor();
        crearCliente();
        Categoria c = crearCategoria("Tortas");
        crearProducto("TC001", 10000, c, true);
        crearProducto("TC002", 5000, c, false);
        idPedido = String.valueOf((Number) leer(mvc.perform(post("/api/pedidos")
                        .header("Authorization", bearerCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\": [{\"codigo\": \"TC001\", \"cantidad\": 1}]}"))
                .andExpect(status().isCreated()).andReturn(), "$.id"));
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder req, String bearer) {
        return req.header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON).content("{}");
    }

    @Test
    void vendedorPuedeVerProductosInactivosYPedidos() throws Exception {
        String t = bearerVendedor();
        mvc.perform(get("/api/productos").param("incluirInactivos", "true").header("Authorization", t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/productos/TC002").header("Authorization", t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
        mvc.perform(get("/api/pedidos").header("Authorization", t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/pedidos").param("estado", "CANCELADO").header("Authorization", t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/pedidos/" + idPedido).header("Authorization", t))
                .andExpect(status().isOk());
        mvc.perform(get("/api/usuarios/me").header("Authorization", t)).andExpect(status().isOk());
    }

    @Test
    void vendedorNoPuedeModificarNiAdministrar() throws Exception {
        String t = bearerVendedor();
        mvc.perform(como(post("/api/productos"), t)).andExpect(status().isForbidden());
        mvc.perform(como(put("/api/productos/TC001"), t)).andExpect(status().isForbidden());
        mvc.perform(como(delete("/api/productos/TC001"), t)).andExpect(status().isForbidden());
        mvc.perform(como(post("/api/categorias"), t)).andExpect(status().isForbidden());
        mvc.perform(como(put("/api/categorias/1"), t)).andExpect(status().isForbidden());
        mvc.perform(como(delete("/api/categorias/1"), t)).andExpect(status().isForbidden());
        mvc.perform(como(patch("/api/pedidos/" + idPedido + "/estado"), t)).andExpect(status().isForbidden());
        mvc.perform(como(delete("/api/pedidos/" + idPedido), t)).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios/1").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(como(post("/api/usuarios"), t)).andExpect(status().isForbidden());
    }

    @Test
    void clienteSigueSinAccesoAInactivosNiAPedidosAjenos() throws Exception {
        String t = bearerCliente();
        mvc.perform(get("/api/productos").param("incluirInactivos", "true").header("Authorization", t))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/productos/TC002").header("Authorization", t))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/pedidos").header("Authorization", t)).andExpect(status().isForbidden());
    }

    @Test
    void sinSesionNoSeListanPedidos() throws Exception {
        mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/pedidos/" + idPedido)).andExpect(status().isUnauthorized());
    }
}
