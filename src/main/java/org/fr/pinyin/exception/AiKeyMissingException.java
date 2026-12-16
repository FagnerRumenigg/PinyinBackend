package org.fr.pinyin.exception;

/** The photo cannot be read before the user saves the key of the AI service. */
public class AiKeyMissingException extends RuntimeException {

    public AiKeyMissingException() {
        super("Cadastre a chave da IA nas Configurações para o programa ler a foto.");
    }
}
