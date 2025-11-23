package pt.ul.fc.css.urbanwheels.exceptions;

/**
 * Exceção lançada quando uma bicicleta não é encontrada na base de dados.
 */
public class BicicletaNotFoundException extends RuntimeException {
    public BicicletaNotFoundException(Long id) {
        super("Bicicleta com id " + id + " não encontrada.");
    }
}
