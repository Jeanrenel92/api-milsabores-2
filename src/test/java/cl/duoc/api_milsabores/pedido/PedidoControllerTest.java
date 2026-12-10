package cl.duoc.api_milsabores.pedido;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.support.IntegracionTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class PedidoControllerTest extends IntegracionTest {

    private static final String UN_PRODUCTO = "{\"items\": [{\"codigo\": \"TC001\", \"cantidad\": 1}]}";

    @BeforeEach
    void datos() {
        crearAdmin();
        crearCliente();
        Categoria tortas = crearCategoria("Tortas");
        crearProducto("TC001", 10000, tortas, true);
        crearProducto("TC002", 5000, tortas, true);
        crearProducto("TC003", 8000, tortas, false);
    }

    private ResultActions crearPedido(String bearer, String json) throws Exception {
        return mvc.perform(post("/api/pedidos").header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private int crearPedidoId(String bearer) throws Exception {
        return leer(crearPedido(bearer, UN_PRODUCTO).andExpect(status().isCreated()).andReturn(), "$.id");
    }

    // ---------- Creación y cálculo ----------

    @Test
    void elServidorCalculaPreciosYAplicaDescuentoEnElPrimerPedido() throws Exception {
        crearPedido(bearerCliente(), """
                {"items": [{"codigo": "TC001", "cantidad": 2}, {"codigo": "tc002", "cantidad": 1}]}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.subtotal").value(25000))
                .andExpect(jsonPath("$.descuento").value(2500))
                .andExpect(jsonPath("$.total").value(22500))
                .andExpect(jsonPath("$.cliente.correo").value(CORREO_CLIENTE))
                .andExpect(jsonPath("$.detalles.length()").value(2))
                .andExpect(jsonPath("$.detalles[0].precioUnitario").value(10000))
                .andExpect(jsonPath("$.detalles[0].subtotal").value(20000));
    }

    @Test
    void elSegundoPedidoNoTieneDescuento() throws Exception {
        String cliente = bearerCliente();
        crearPedido(cliente, UN_PRODUCTO).andExpect(jsonPath("$.descuento").value(1000));
        crearPedido(cliente, UN_PRODUCTO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descuento").value(0))
                .andExpect(jsonPath("$.total").value(10000));
    }

    @Test
    void siElPrimerPedidoSeCancelaElSiguienteConservaElDescuento() throws Exception {
        int id = crearPedidoId(bearerCliente());
        mvc.perform(delete("/api/pedidos/" + id).header("Authorization", bearerAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));

        crearPedido(bearerCliente(), UN_PRODUCTO).andExpect(jsonPath("$.descuento").value(1000));
    }

    @Test
    void productosRepetidosSeSumanEnUnSoloDetalle() throws Exception {
        crearPedido(bearerCliente(), """
                {"items": [{"codigo": "TC001", "cantidad": 1}, {"codigo": "tc001", "cantidad": 2}]}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.detalles.length()").value(1))
                .andExpect(jsonPath("$.detalles[0].cantidad").value(3));
    }

    @Test
    void rechazaProductosInactivosInexistentesYCantidadesInvalidas() throws Exception {
        String cliente = bearerCliente();
        crearPedido(cliente, "{\"items\": [{\"codigo\": \"TC003\", \"cantidad\": 1}]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.items").exists());
        crearPedido(cliente, "{\"items\": [{\"codigo\": \"NOEXISTE\", \"cantidad\": 1}]}")
                .andExpect(status().isBadRequest());
        crearPedido(cliente, "{\"items\": [{\"codigo\": \"TC001\", \"cantidad\": 0}]}")
                .andExpect(status().isBadRequest());
        crearPedido(cliente, "{\"items\": []}")
                .andExpect(status().isBadRequest());
        crearPedido(cliente, """
                {"items": [{"codigo": "TC001", "cantidad": 60}, {"codigo": "TC001", "cantidad": 60}]}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearPedidoSinSesionDa401() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(UN_PRODUCTO))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Consulta ----------

    @Test
    void clienteVeSusPedidosPeroNoLosAjenos() throws Exception {
        int id = crearPedidoId(bearerCliente());
        crearUsuario("otro@gmail.com", "1000005-K", Rol.CLIENTE);
        String otro = bearer("otro@gmail.com");

        mvc.perform(get("/api/pedidos/mios").header("Authorization", bearerCliente()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/pedidos/mios").header("Authorization", otro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/pedidos/" + id).header("Authorization", otro))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/pedidos/" + id).header("Authorization", bearerAdmin()))
                .andExpect(status().isOk());
    }

    @Test
    void soloAdminListaTodosLosPedidosYFiltraPorEstado() throws Exception {
        crearPedidoId(bearerCliente());
        mvc.perform(get("/api/pedidos").header("Authorization", bearerCliente()))
                .andExpect(status().isForbidden());

        String admin = bearerAdmin();
        mvc.perform(get("/api/pedidos").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/pedidos").param("estado", "PAGADO").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/pedidos").param("estado", "INVENTADO").header("Authorization", admin))
                .andExpect(status().isBadRequest());
    }

    // ---------- Estados ----------

    @Test
    void adminAvanzaElEstadoSoloPorTransicionesValidas() throws Exception {
        int id = crearPedidoId(bearerCliente());
        String admin = bearerAdmin();
        String url = "/api/pedidos/" + id + "/estado";

        mvc.perform(patch(url).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\": \"PAGADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADO"));
        mvc.perform(patch(url).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\": \"CANCELADO\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch(url).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\": \"ENTREGADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADO"));
    }

    @Test
    void clienteNoPuedeCambiarEstadoNiCancelar() throws Exception {
        String cliente = bearerCliente();
        int id = crearPedidoId(cliente);
        mvc.perform(patch("/api/pedidos/" + id + "/estado").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"PAGADO\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/pedidos/" + id).header("Authorization", cliente))
                .andExpect(status().isForbidden());
    }

    @Test
    void cambiarEstadoConValorInvalidoDa400() throws Exception {
        int id = crearPedidoId(bearerCliente());
        mvc.perform(patch("/api/pedidos/" + id + "/estado").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"XYZ\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.estado").exists());
    }

    @Test
    void crearPedidoConCantidadDecimalDa400() throws Exception {
        crearPedido(bearerCliente(), "{\"items\": [{\"codigo\": \"TC001\", \"cantidad\": 1.5}]}")
                .andExpect(status().isBadRequest());
    }
}
