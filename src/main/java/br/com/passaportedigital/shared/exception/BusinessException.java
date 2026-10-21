package br.com.passaportedigital.shared.exception;
import org.springframework.http.HttpStatus;

/**
 * Base das excecoes de regra de negocio. Cada subclasse define o status HTTP
 * que o {@code GlobalExceptionHandler} devolve.
 */
public abstract class BusinessException extends RuntimeException {

  private final HttpStatus status;

  protected BusinessException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }

  public HttpStatus getStatus() {
    return status;
  }
}