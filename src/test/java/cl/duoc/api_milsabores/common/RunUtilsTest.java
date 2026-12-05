package cl.duoc.api_milsabores.common;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.api_milsabores.common.validation.RunUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RunUtilsTest {

    @ParameterizedTest
    @ValueSource(strings = {"19.011.022-2", "190110222", "11111111-1", "11.111.112-k", "1000005-K"})
    void aceptaRunesValidos(String run) {
        assertThat(RunUtils.esValido(run)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"19011022K", "11111111-2", "12345", "abcdefghi", "", "1234567890"})
    void rechazaRunesInvalidos(String run) {
        assertThat(RunUtils.esValido(run)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"19.011.022-2", " 19011022-2 ", "190110222"})
    void normalizaQuitandoPuntosGuionYEspacios(String run) {
        assertThat(RunUtils.normalizar(run)).isEqualTo("190110222");
    }
}
