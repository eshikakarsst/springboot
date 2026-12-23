package edu.sst.campusequipmentlending.exception;

import edu.sst.campusequipmentlending.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private ErrorResponse error(HttpStatus status, String message, HttpServletRequest request, Map<String, String> errors) {
    return new ErrorResponse(status.value(), message, request.getRequestURI(), errors);
  }

  @ExceptionHandler(LendingDeskProfileNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleLendingDeskProfileNotFound(LendingDeskProfileNotFoundException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of()));
  }

  @ExceptionHandler(EquipmentItemNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleEquipmentItemNotFound(EquipmentItemNotFoundException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of()));
  }

  @ExceptionHandler(DuplicateLendingDeskProfileEmailException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateLendingDeskProfileEmail(DuplicateLendingDeskProfileEmailException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(error(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of()));
  }

  @ExceptionHandler(InvalidRequestException.class)
  public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> errors = new LinkedHashMap<>();
    for (FieldError field : ex.getBindingResult().getFieldErrors()) {
      errors.put(field.getField(), field.getDefaultMessage());
    }
    return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors));
  }

  @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
  public ResponseEntity<ErrorResponse> handleParameterValidation(Exception ex, HttpServletRequest request) {
    Map<String, String> errors = new LinkedHashMap<>();
    if (ex instanceof ConstraintViolationException violation) {
      violation.getConstraintViolations().forEach(
          v -> {
            String path = v.getPropertyPath().toString();
            String parameter = path.substring(path.lastIndexOf('.') + 1);
            errors.put(parameter, v.getMessage());
          });
    } else {
      errors.put("parameter", ex.getMessage());
    }
    return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors));
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
      MissingServletRequestParameterException.class})
  public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex, HttpServletRequest request) {
    return ResponseEntity.badRequest().body(error(HttpStatus.BAD_REQUEST, "Malformed or missing request parameter", request, Map.of()));
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(error(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", request, Map.of()));
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type", request, Map.of()));
  }

  @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
  public ResponseEntity<ErrorResponse> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
        .body(error(HttpStatus.NOT_ACCEPTABLE, "Not acceptable", request, Map.of()));
  }

  @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
  public ResponseEntity<ErrorResponse> handleNotFound(Exception ex, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(error(HttpStatus.NOT_FOUND, "Not found", request, Map.of()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request) {
    log.error("Unexpected server error for {}", request.getRequestURI(), ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of()));
  }
}
