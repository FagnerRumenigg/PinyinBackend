package org.fr.pinyin.domain;

/** The colors of the interface that the user can change; the screen reads them as --color-{value}. */
public enum ColorToken implements NamedChoice {
    BACKGROUND,
    SURFACE,
    MASTHEAD,
    MASTHEAD_TEXT,
    MASTHEAD_CURRENT,
    MASTHEAD_CURRENT_TEXT,
    TEXT,
    TEXT_MUTED,
    PRIMARY,
    ON_PRIMARY,
    ACCENT,
    EMPHASIS,
    CHOICE,
    CHOICE_TEXT,
    CHOICE_MARK,
    ERROR,
    LINE,
    FRAME,
    FRAME_LIGHT,
    FRAME_DARK,
    FRAME_TEXT,
    SHELF_BACK,
    SHELF_SIDE,
    PLANK,
    PLANK_EDGE
}
