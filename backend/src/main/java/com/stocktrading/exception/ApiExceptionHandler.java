package com.stocktrading.exception;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<?> notFound(ResourceNotFoundException ex){return error(HttpStatus.NOT_FOUND,ex.getMessage());}
    @ExceptionHandler(BadRequestException.class)
    ResponseEntity<?> bad(BadRequestException ex){return error(HttpStatus.BAD_REQUEST,ex.getMessage());}
    @ExceptionHandler(DuplicateResourceException.class)
    ResponseEntity<?> duplicate(DuplicateResourceException ex){return error(HttpStatus.CONFLICT,ex.getMessage());}
    @ExceptionHandler({MethodArgumentNotValidException.class,ConstraintViolationException.class,IllegalArgumentException.class})
    ResponseEntity<?> invalid(Exception ex){return error(HttpStatus.BAD_REQUEST,"Invalid request");}
    private ResponseEntity<Map<String,Object>> error(HttpStatus status,String message){
        return ResponseEntity.status(status).body(Map.of("timestamp",Instant.now().toString(),"status",status.value(),"error",status.getReasonPhrase(),"message",message));
    }
}
