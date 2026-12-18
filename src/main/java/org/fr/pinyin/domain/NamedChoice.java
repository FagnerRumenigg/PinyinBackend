package org.fr.pinyin.domain;

import java.util.Locale;

/** An option of the appearance that travels as a short lowercase name, such as "sidebar-text". */
public interface NamedChoice {

    /** Provided by every enum. */
    String name();

    default String value() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
