package cl.duoc.api_milsabores.common.error;

import static org.junit.jupiter.api.Assertions.assertThrows;

import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.support.IntegracionTest;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ErrorDuplicadoTest extends IntegracionTest {

    @Test
    void violacionDeUnicidadEnBdSeMapeaA409SinExponerSql() {
        crearCategoria("Tortas");
        DataIntegrityViolationException ex = assertThrows(DataIntegrityViolationException.class,
                () -> categorias.saveAndFlush(new Categoria("Tortas")));

        ResponseEntity<ApiError> r = new GlobalExceptionHandler().manejarIntegridad(ex);

        org.junit.jupiter.api.Assertions.assertEquals(HttpStatus.CONFLICT, r.getStatusCode());
        org.junit.jupiter.api.Assertions.assertEquals(
                "La operación entra en conflicto con datos existentes.", r.getBody().mensaje());
        String cuerpo = r.getBody().toString().toLowerCase();
        org.junit.jupiter.api.Assertions.assertFalse(cuerpo.contains("insert") || cuerpo.contains("constraint"));
    }
}
