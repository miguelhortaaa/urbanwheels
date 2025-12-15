package pt.ul.fc.css.urbanwheels.exceptions;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pt.ul.fc.css.urbanwheels.dto.ErrorResponse;

/** Handler global responsável por transformar exceções em respostas HTTP apropriadas. */
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(EstacaoNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleEstacaoNotFound(EstacaoNotFoundException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(UtilizadorNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleUtilizadorNotFound(UtilizadorNotFoundException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(BicicletaNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleBicicletaNotFound(BicicletaNotFoundException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(NumberFormatException.class)
  public ResponseEntity<ErrorResponse> handleNumberFormat(NumberFormatException ex) {
    String message = ex.getMessage();
    // Melhorar mensagem para coordenadas
    if (message != null && (message.contains("latitude") || message.contains("longitude"))) {
      message = "Formato inválido para coordenadas. Use números decimais (ex: 10.000000)";
    } else {
      message = "Erro ao processar parâmetros numéricos: " + (message != null ? message : "formato inválido");
    }
    ErrorResponse error =
        new ErrorResponse(message, HttpStatus.BAD_REQUEST.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }
  
  @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(
      org.springframework.web.method.annotation.MethodArgumentTypeMismatchException ex) {
    String paramName = ex.getName() != null ? ex.getName() : "desconhecido";
    String paramValue = ex.getValue() != null ? String.valueOf(ex.getValue()) : "null";
    Class<?> requiredType = ex.getRequiredType();
    String expectedType = "tipo desconhecido";
    if (requiredType != null) {
      expectedType = requiredType.getSimpleName();
    }
    String message = "Parâmetro '" + paramName + "' com valor inválido: '" + paramValue + "'. " +
                     "Esperado: " + expectedType;
    ErrorResponse error =
        new ErrorResponse(message, HttpStatus.BAD_REQUEST.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(pt.ul.fc.css.urbanwheels.weatherwise.business.exception.ApplicationException.class)
  public ResponseEntity<ErrorResponse> handleApplicationException(
      pt.ul.fc.css.urbanwheels.weatherwise.business.exception.ApplicationException ex) {
    ErrorResponse error =
        new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(), LocalDateTime.now());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }
}
