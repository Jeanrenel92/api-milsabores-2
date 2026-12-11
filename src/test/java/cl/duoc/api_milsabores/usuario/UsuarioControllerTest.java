package cl.duoc.api_milsabores.usuario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.model.Usuario;
import cl.duoc.api_milsabores.support.IntegracionTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class UsuarioControllerTest extends IntegracionTest {

    private Usuario admin;
    private Usuario cliente;

    @BeforeEach
    void datos() {
        admin = crearAdmin();
        cliente = crearCliente();
    }

    private static String usuarioJson(String run, String correo, String clave, String rol) {
        return """
                {
                  "run": "%s", "nombre": "Ana", "apellidos": "Pérez", "correo": "%s",
                  "contrasena": "%s", "fechaNacimiento": "2000-05-10",
                  "region": "Región Metropolitana de Santiago", "comuna": "Santiago",
                  "direccion": "Calle 1", "rol": "%s"
                }
                """.formatted(run, correo, clave, rol);
    }

    // ---------- Permisos ----------

    @Test
    void soloAdminPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios").header("Authorization", bearerCliente()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("Authorization", bearerAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listarFiltraPorTexto() throws Exception {
        mvc.perform(get("/api/usuarios").param("q", "cliente@").header("Authorization", bearerAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].correo").value(CORREO_CLIENTE));
    }

    // ---------- Crear y editar ----------

    @Test
    void adminCreaUnAdministrador() throws Exception {
        mvc.perform(post("/api/usuarios").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("1000005-K", "nuevo@duoc.cl", "clave1", "ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void adminCreaYEditaUnVendedor() throws Exception {
        String creado = mvc.perform(post("/api/usuarios").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("1000005-K", "vende@duoc.cl", "clave1", "VENDEDOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("VENDEDOR"))
                .andReturn().getResponse().getContentAsString();
        Number id = com.jayway.jsonpath.JsonPath.read(creado, "$.id");

        mvc.perform(put("/api/usuarios/" + id).header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("1000005-K", "vende@duoc.cl", "", "CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test
    void elTokenDelVendedorLlevaSuRol() throws Exception {
        crearVendedor();
        mvc.perform(get("/api/usuarios/me").header("Authorization", bearerVendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("VENDEDOR"));
    }

    @Test
    void rolInexistenteSeRechaza() throws Exception {
        mvc.perform(post("/api/usuarios").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("1000005-K", "x@duoc.cl", "clave1", "SUPERUSUARIO")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearUsuarioExigeContrasena() throws Exception {
        mvc.perform(post("/api/usuarios").header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("1000005-K", "nuevo@duoc.cl", "", "CLIENTE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasena").exists());
    }

    @Test
    void editarConContrasenaVaciaConservaLaActual() throws Exception {
        mvc.perform(put("/api/usuarios/" + cliente.getId()).header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("19.011.022-2", CORREO_CLIENTE, "", "CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana"));

        // La contraseña original sigue funcionando.
        loginResult(CORREO_CLIENTE, CLAVE);
    }

    @Test
    void adminNoPuedeQuitarseSuPropioRol() throws Exception {
        mvc.perform(put("/api/usuarios/" + admin.getId()).header("Authorization", bearerAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("11111111-1", CORREO_ADMIN, "", "CLIENTE")))
                .andExpect(status().isConflict());
    }

    // ---------- Eliminar ----------

    @Test
    void adminNoPuedeEliminarSuPropiaCuenta() throws Exception {
        mvc.perform(delete("/api/usuarios/" + admin.getId()).header("Authorization", bearerAdmin()))
                .andExpect(status().isConflict());
    }

    @Test
    void noSeEliminaUnUsuarioConPedidos() throws Exception {
        Categoria c = crearCategoria("Tortas");
        crearProducto("TC001", 10000, c, true);
        mvc.perform(post("/api/pedidos").header("Authorization", bearerCliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\": [{\"codigo\": \"TC001\", \"cantidad\": 1}]}"))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/usuarios/" + cliente.getId()).header("Authorization", bearerAdmin()))
                .andExpect(status().isConflict());
    }

    @Test
    void eliminarUsuarioSinPedidosAunqueTengaSesiones() throws Exception {
        bearerCliente(); // deja un refresh token guardado
        Usuario otro = crearUsuario("otro@gmail.com", "1000005-K", Rol.CLIENTE);

        mvc.perform(delete("/api/usuarios/" + cliente.getId()).header("Authorization", bearerAdmin()))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/usuarios/" + otro.getId()).header("Authorization", bearerAdmin()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/" + cliente.getId()).header("Authorization", bearerAdmin()))
                .andExpect(status().isNotFound());
    }

    // ---------- Perfil propio ----------

    @Test
    void clienteVeYEditaSuPerfil() throws Exception {
        String token = bearerCliente();
        mvc.perform(get("/api/usuarios/me").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(CORREO_CLIENTE));

        mvc.perform(put("/api/usuarios/me").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Ana María", "apellidos": "Soto", "contrasena": "",
                                 "fechaNacimiento": "1999-01-01", "region": "Región de Valparaíso",
                                 "comuna": "Viña del Mar", "direccion": "Calle 2"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana María"))
                .andExpect(jsonPath("$.comuna").value("Viña del Mar"))
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }
}
