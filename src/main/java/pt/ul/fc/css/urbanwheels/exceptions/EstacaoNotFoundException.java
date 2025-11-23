package pt.ul.fc.css.urbanwheels.exceptions;

/**
 * Exceção lançada quando uma estação não é encontrada na base de dados.
 */
public class EstacaoNotFoundException extends RuntimeException {

    public EstacaoNotFoundException(Long id) {
        super("Estação com id " + id + " não encontrada.");
    }
}
