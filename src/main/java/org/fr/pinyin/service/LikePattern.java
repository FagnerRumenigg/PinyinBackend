package org.fr.pinyin.service;

/** LIKE patterns in which the characters typed by the user have no special meaning. */
final class LikePattern {

    private LikePattern() {
    }

    static String containing(String text) {
        String literal = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + literal + "%";
    }
}
