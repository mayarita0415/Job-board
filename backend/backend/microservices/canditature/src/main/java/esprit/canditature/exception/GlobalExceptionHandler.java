package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<?> notFound() {
        return ResponseEntity.status(404)
                .body(Map.of(
                        "message", "Candidat ou job introuvable"));
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<?> unavailable() {
        return ResponseEntity.status(503)
                .body(Map.of(
                        "message", "Microservice indisponible"));
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<?> decodeError() {
        return ResponseEntity.status(502)
                .body(Map.of(
                        "message", "Reponse distante illisible"));
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<?> feignError(FeignException e) {

        int status = e.status() == 503 || e.status() == -1
                ? 503 : 502;

        return ResponseEntity.status(status)
                .body(Map.of(
                        "message", "Erreur de communication distante"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> duplicate() {
        return ResponseEntity.status(409)
                .body(Map.of(
                        "message", "Conflit de donnees"));
    }
}