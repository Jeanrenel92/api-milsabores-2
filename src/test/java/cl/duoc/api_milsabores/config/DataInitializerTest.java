package cl.duoc.api_milsabores.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.support.IntegracionTest;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class DataInitializerTest extends IntegracionTest {

    @Autowired
    DataInitializer initializer;

    @Test
    void cargaElCatalogoYLaCuentaAdminEnUnaBaseVacia() throws Exception {
        initializer.run(null);

        assertThat(categorias.count()).isEqualTo(8);
        assertThat(productos.count()).isEqualTo(16);
        assertThat(usuarios.countByRol(Rol.ADMIN)).isEqualTo(1);

        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", Matchers.hasSize(16)));
        loginResult(CORREO_ADMIN, "admin123");
    }

    @Test
    void lasSemillasTraenStockConAlgunosBajosYAlMenosUnoAgotado() throws Exception {
        initializer.run(null);

        assertThat(productos.findAll()).allMatch(p -> p.getStock() != null && p.getStock() >= 0);
        assertThat(productos.findAll()).anyMatch(p -> p.getStock() == 0);
        assertThat(productos.findAll()).anyMatch(p -> p.isStockBajo() && p.getStock() > 0);
        assertThat(productos.findAll()).anyMatch(p -> !p.isStockBajo());
    }

    @Test
    void noDuplicaDatosAlReiniciar() throws Exception {
        initializer.run(null);
        initializer.run(null);

        assertThat(categorias.count()).isEqualTo(8);
        assertThat(productos.count()).isEqualTo(16);
        assertThat(usuarios.count()).isEqualTo(1);
    }

    @Test
    void creaElAdminAunqueYaHayaClientesRegistrados() throws Exception {
        crearCliente();

        initializer.run(null);

        assertThat(usuarios.countByRol(Rol.ADMIN)).isEqualTo(1);
        assertThat(usuarios.countByRol(Rol.CLIENTE)).isEqualTo(1);
        loginResult(CORREO_ADMIN, "admin123");
    }
}
