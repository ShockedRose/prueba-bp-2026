package com.acme.banco.exception;

import com.acme.banco.dto.ErrorResponse;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException e) {
    return build(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
  }

  @ExceptionHandler(BusinessException.class)
  ResponseEntity<ErrorResponse> business(BusinessException e) {
    return build(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e) {
    Map<String, String> errors = new LinkedHashMap<>();
    e.getBindingResult()
        .getFieldErrors()
        .forEach(x -> errors.put(x.getField(), x.getDefaultMessage()));
    return build(HttpStatus.BAD_REQUEST, "Datos invalidos", errors);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<ErrorResponse> integrity(DataIntegrityViolationException e) {
    return build(
        HttpStatus.CONFLICT, "El registro viola una restriccion de unicidad o relacion", Map.of());
  }

  private ResponseEntity<ErrorResponse> build(
      HttpStatus status, String message, Map<String, String> errors) {
    return ResponseEntity.status(status)
        .body(new ErrorResponse(LocalDateTime.now(), status.value(), message, errors));
  }
}
