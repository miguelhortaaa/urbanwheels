package pt.ul.fc.css.urbanwheels.exceptions;

/**
 * Exceção genérica para violações das regras de negócio.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
