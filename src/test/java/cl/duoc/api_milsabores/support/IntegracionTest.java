package cl.duoc.api_milsabores.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.common.validation.RunUtils;
import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.model.Producto;
import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.model.Usuario;
import cl.duoc.api_milsabores.repository.CategoriaRepository;
import cl.duoc.api_milsabores.repository.DetallePedidoRepository;
import cl.duoc.api_milsabores.repository.PedidoRepository;
import cl.duoc.api_milsabores.repository.ProductoRepository;
import cl.duoc.api_milsabores.repository.RefreshTokenRepository;
import cl.duoc.api_milsabores.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Base de tests de integración: app completa sobre H2, base limpia en cada test. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class IntegracionTest {

    protected static final String CLAVE = "clave1";
    protected static final String CORREO_ADMIN = "admin@duoc.cl";
    protected static final String CORREO_VENDEDOR = "vendedor@duoc.cl";
    protected static final String CORREO_CLIENTE = "cliente@gmail.com";
    protected static final String REGION = "Región Metropolitana de Santiago";
    protected static final String COMUNA = "Santiago";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected UsuarioRepository usuarios;

    @Autowired
    protected CategoriaRepository categorias;

    @Autowired
    protected ProductoRepository productos;

    @Autowired
    protected PedidoRepository pedidos;

    @Autowired
    protected DetallePedidoRepository detalles;

    @Autowired
    protected RefreshTokenRepository refreshTokens;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @BeforeEach
    void limpiarBase() {
        detalles.deleteAllInBatch();
        pedidos.deleteAllInBatch();
        refreshTokens.deleteAllInBatch();
        productos.deleteAllInBatch();
        categorias.deleteAllInBatch();
        usuarios.deleteAllInBatch();
    }

    // ---------- Datos ----------

    protected Usuario crearUsuario(String correo, String run, Rol rol) {
        Usuario u = new Usuario();
        u.setRun(RunUtils.normalizar(run));
        u.setNombre("Nombre");
        u.setApellidos("Apellido Prueba");
        u.setCorreo(correo);
        u.setPasswordHash(passwordEncoder.encode(CLAVE));
        u.setFechaNacimiento(LocalDate.of(2000, 5, 10));
        u.setRegion(REGION);
        u.setComuna(COMUNA);
        u.setDireccion("Av. Siempre Viva 123");
        u.setRol(rol);
        return usuarios.save(u);
    }

    protected Usuario crearAdmin() {
        return crearUsuario(CORREO_ADMIN, "11111111-1", Rol.ADMIN);
    }

    protected Usuario crearVendedor() {
        return crearUsuario(CORREO_VENDEDOR, "12.345.678-5", Rol.VENDEDOR);
    }

    protected Usuario crearCliente() {
        return crearUsuario(CORREO_CLIENTE, "19.011.022-2", Rol.CLIENTE);
    }

    protected Categoria crearCategoria(String nombre) {
        return categorias.save(new Categoria(nombre));
    }

    protected Producto crearProducto(String codigo, int precio, Categoria categoria, boolean activo) {
        Producto p = new Producto(codigo);
        p.setNombre("Producto " + codigo);
        p.setDescripcion("Descripción de " + codigo);
        p.setPrecio(precio);
        p.setImagenUrl("https://example.com/" + codigo + ".png");
        p.setCategoria(categoria);
        p.setActivo(activo);
        p.setStock(100);
        return productos.save(p);
    }

    // ---------- Sesión ----------

    protected MvcResult loginResult(String correo, String clave) throws Exception {
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo": "%s", "contrasena": "%s"}
                                """.formatted(correo, clave)))
                .andExpect(status().isOk())
                .andReturn();
    }

    /** Inicia sesión y devuelve el header "Bearer ..." listo para usar. */
    protected String bearer(String correo) throws Exception {
        String body = loginResult(correo, CLAVE).getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.accessToken");
    }

    protected String bearerAdmin() throws Exception {
        return bearer(CORREO_ADMIN);
    }

    protected String bearerVendedor() throws Exception {
        return bearer(CORREO_VENDEDOR);
    }

    protected String bearerCliente() throws Exception {
        return bearer(CORREO_CLIENTE);
    }

    protected static <T> T leer(MvcResult result, String jsonPath) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), jsonPath);
    }
}
