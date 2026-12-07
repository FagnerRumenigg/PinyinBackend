package org.fr.pinyin.library;

/**
 * Volume of an edition: unknown (no number), single (zero) or numbered (positive).
 */
public record Volume(Integer number) {

    private static final int SINGLE_NUMBER = 0;

    public Volume {
        if (number != null && number < SINGLE_NUMBER) {
            throw new IllegalArgumentException("O volume não pode ser negativo.");
        }
    }

    public static Volume unknown() {
        return new Volume(null);
    }

    public static Volume single() {
        return new Volume(SINGLE_NUMBER);
    }

    public static Volume numbered(int number) {
        if (number <= SINGLE_NUMBER) {
            throw new IllegalArgumentException("O número do volume deve ser maior que zero.");
        }
        return new Volume(number);
    }

    public boolean isUnknown() {
        return number == null;
    }

    public boolean isSingle() {
        return number != null && number == SINGLE_NUMBER;
    }
}
