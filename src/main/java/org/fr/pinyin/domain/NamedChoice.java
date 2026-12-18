package org.fr.pinyin.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** An option of the appearance that travels as a short lowercase name, such as "masthead-text". */
public interface NamedChoice {

    /** Provided by every enum. */
    String name();

    default String value() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /** The option written as {@code value}, if the enum has one. */
    static <E extends Enum<E> & NamedChoice> Optional<E> find(Class<E> options, String value) {
        return Arrays.stream(options.getEnumConstants()).filter(option -> option.value().equals(value)).findFirst();
    }
}
