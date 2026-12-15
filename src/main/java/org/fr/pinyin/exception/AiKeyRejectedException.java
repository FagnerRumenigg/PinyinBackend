package org.fr.pinyin.exception;

/** The AI service did not accept the saved key. */
public class AiKeyRejectedException extends RuntimeException {

    public AiKeyRejectedException() {
        super("O serviço de IA recusou a chave. Confira a chave nas Configurações.");
    }
}
