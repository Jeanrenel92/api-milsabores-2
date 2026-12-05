package cl.duoc.api_milsabores.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.support.IntegracionTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class AuthControllerTest extends IntegracionTest {

    private static final String COOKIE = "ms_refresh";

    @BeforeEach
    void datos() {
        crearCliente();
    }

    private static String registro(String run, String correo, String clave, String comuna) {
        return """
                {
                  "run": "%s", "nombre": "Ana", "apellidos": "Pérez Soto", "correo": "%s",
                  "contrasena": "%s", "fechaNacimiento": "2000-05-10",
                  "region": "Región Metropolitana de Santiago", "comuna": "%s",
                  "direccion": "Av. Siempre Viva 123"
                }
                """.formatted(run, correo, clave, comuna);
    }

    // ---------- Registro ----------

    @Test
    void registrarCreaUnClienteSinExponerLaContrasena() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("1000005-K", "Ana@Duoc.cl", "clave1", "Santiago")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.correo").value("ana@duoc.cl"))
                .andExpect(jsonPath("$.run").value("1000005K"))
                .andExpect(jsonPath("$.contrasena").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void registrarRechazaRunCorreoYContrasenaInvalidos() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("11111111-2", "ana@hotmail.com", "123", "Santiago")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.run").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.contrasena").exists());
    }

    @Test
    void registrarRechazaComunaQueNoEsDeLaRegion() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("1000005-K", "ana@gmail.com", "clave1", "Valparaíso")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.comuna").exists());
    }

    @Test
    void registrarRechazaCorreoORunRepetido() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("1000005-K", CORREO_CLIENTE.toUpperCase(), "clave1", "Santiago")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.correo").exists());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("19011022-2", "otra@gmail.com", "clave1", "Santiago")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errores.run").exists());
    }

    // ---------- Login y sesión ----------

    @Test
    void loginEntregaAccessTokenYCookieDeRefreshHttpOnly() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\": \" CLIENTE@gmail.com \", \"contrasena\": \"clave1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.usuario.correo").value(CORREO_CLIENTE))
                .andExpect(cookie().exists(COOKIE))
                .andExpect(cookie().httpOnly(COOKIE, true))
                .andExpect(cookie().path(COOKIE, "/api/auth"));
    }

    @Test
    void loginConContrasenaIncorrectaDa401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\": \"cliente@gmail.com\", \"contrasena\": \"otra1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void meDevuelveElUsuarioDelToken() throws Exception {
        mvc.perform(get("/api/usuarios/me").header("Authorization", bearerCliente()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(CORREO_CLIENTE));
    }

    @Test
    void meSinTokenOTokenFalsoDa401() throws Exception {
        mvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Refresh y logout ----------

    @Test
    void refreshRotaElTokenYReusarUnoViejoCierraTodasLasSesiones() throws Exception {
        String original = refreshDe(loginResult(CORREO_CLIENTE, CLAVE));

        MvcResult renovado = mvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, original)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(cookie().value(COOKIE, not(original)))
                .andReturn();
        String nuevo = refreshDe(renovado);

        // Reusar un token rotado revoca todas las sesiones.
        mvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, original)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, nuevo)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshSinCookieDa401() throws Exception {
        mvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevocaElRefreshYBorraLaCookie() throws Exception {
        String refresh = refreshDe(loginResult(CORREO_CLIENTE, CLAVE));

        mvc.perform(post("/api/auth/logout").cookie(new Cookie(COOKIE, refresh)))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge(COOKIE, 0));

        mvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, refresh)))
                .andExpect(status().isUnauthorized());
    }

    private static String refreshDe(MvcResult result) {
        Cookie c = result.getResponse().getCookie(COOKIE);
        assertThat(c).isNotNull();
        return c.getValue();
    }
}
