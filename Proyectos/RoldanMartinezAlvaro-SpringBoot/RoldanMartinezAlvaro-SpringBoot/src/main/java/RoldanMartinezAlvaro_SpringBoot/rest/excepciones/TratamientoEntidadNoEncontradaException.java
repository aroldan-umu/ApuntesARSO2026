package RoldanMartinezAlvaro_SpringBoot.rest.excepciones;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import RoldanMartinezAlvaro_SpringBoot.excepciones.EntidadNoEncontrada;

@ControllerAdvice
public class TratamientoEntidadNoEncontradaException {

	@ExceptionHandler(EntidadNoEncontrada.class)
    public ResponseEntity<Map<String, String>> manejar(EntidadNoEncontrada ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errors);
    }
}
