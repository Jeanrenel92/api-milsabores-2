package cl.duoc.api_milsabores.common;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.api_milsabores.common.validation.CorreoPermitido;
import cl.duoc.api_milsabores.common.validation.RegionesChile;
import cl.duoc.api_milsabores.common.validation.Reglas;
import cl.duoc.api_milsabores.model.EstadoPedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests unitarios (sin Spring) de las reglas de validación y de negocio simples. */
class ValidacionesTest {

    private final CorreoPermitido.Validador correo = new CorreoPermitido.Validador();

    @ParameterizedTest
    @ValueSource(strings = {"ana@duoc.cl", "profe@profesor.duoc.cl", "ANA@GMAIL.COM", " ana@gmail.com "})
    void aceptaCorreosDeDominiosPermitidos(String valor) {
        assertThat(correo.isValid(valor, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana@hotmail.com", "ana@duoc.cl.com", "a b@gmail.com", "ana@@gmail.com", "gmail.com"})
    void rechazaCorreosDeOtrosDominiosOMalFormados(String valor) {
        assertThat(correo.isValid(valor, null)).isFalse();
    }

    @Test
    void correoVacioLoDejaAlNotBlank() {
        assertThat(correo.isValid(null, null)).isTrue();
        assertThat(correo.isValid("  ", null)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"abcd, true", "abcdefghij, true", "abc, false", "abcdefghijk, false", "' abcd', false", "'', true"})
    void contrasenaDe4A10CaracteresSinEspaciosEnLosExtremos(String clave, boolean valida) {
        assertThat(clave.matches(Reglas.CONTRASENA_REGEX)).isEqualTo(valida);
    }

    @Test
    void comunaDebePertenecerALaRegion() {
        assertThat(RegionesChile.comunaPerteneceARegion("Región Metropolitana de Santiago", "Maipú")).isTrue();
        assertThat(RegionesChile.comunaPerteneceARegion("Región Metropolitana de Santiago", "Valparaíso")).isFalse();
        assertThat(RegionesChile.comunaPerteneceARegion("Región Inventada", "Santiago")).isFalse();
        assertThat(RegionesChile.todas()).hasSize(16);
    }

    @ParameterizedTest
    @CsvSource({
            "PENDIENTE, PAGADO, true",
            "PENDIENTE, CANCELADO, true",
            "PENDIENTE, ENTREGADO, false",
            "PAGADO, ENTREGADO, true",
            "PAGADO, CANCELADO, false",
            "ENTREGADO, CANCELADO, false",
            "CANCELADO, PENDIENTE, false"
    })
    void transicionesDeEstadoDelPedido(EstadoPedido desde, EstadoPedido hacia, boolean permitida) {
        assertThat(desde.puedePasarA(hacia)).isEqualTo(permitida);
    }
}
