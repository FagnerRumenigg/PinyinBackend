package org.fr.pinyin.exception;

/** A change to a series, an author or a person that cannot be made as things are. */
public class RegistryConflictException extends RuntimeException {

    private RegistryConflictException(String message) {
        super(message);
    }

    public static RegistryConflictException nameTaken(String name) {
        return new RegistryConflictException("Já existe “" + name + "”. Confirme para juntar os dois.");
    }

    public static RegistryConflictException openLoan(String person) {
        return new RegistryConflictException(
                person + " está com um empréstimo em aberto. Registre a devolução antes de excluir.");
    }
}
