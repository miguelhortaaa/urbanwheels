package pt.ul.fc.css.urbanwheels.exceptions;

/**
 * Exceção lançada quando um utilizador não é encontrado na base de dados.
 */
public class UtilizadorNotFoundException extends RuntimeException {

    public UtilizadorNotFoundException(Long id) {
        super("Utilizador com id " + id + " não encontrado.");
    }

    public UtilizadorNotFoundException(String email) {
        super("Utilizador com email " + email + " não encontrado.");
    }
}
