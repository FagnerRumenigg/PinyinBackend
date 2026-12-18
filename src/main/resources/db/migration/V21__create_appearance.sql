-- How the user wants the application to look. The only row is the choice; no row means the standard look.
CREATE TABLE appearance (
    id               INTEGER PRIMARY KEY CHECK (id = 1),
    look             TEXT NOT NULL,
    theme            TEXT NOT NULL,
    button_style     TEXT NOT NULL,
    title_font       TEXT NOT NULL,
    body_font        TEXT NOT NULL,
    still_animations TEXT NOT NULL
);

-- The colors the user changed over the look, apart for each scheme (light or dark)
CREATE TABLE appearance_color (
    scheme TEXT NOT NULL,
    token  TEXT NOT NULL,
    color  TEXT NOT NULL,
    PRIMARY KEY (scheme, token)
);
