package pt.ul.fc.css.urbanwheels.exceptions;

/**
 * Exceção lançada quando uma viagem não é encontrada na base de dados.
 */
public class ViagemNotFoundException extends RuntimeException {

    public ViagemNotFoundException(Long id) {
        super("Viagem com id " + id + " não encontrada.");
    }
}
