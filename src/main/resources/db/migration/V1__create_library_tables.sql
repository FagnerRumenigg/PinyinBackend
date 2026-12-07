CREATE TABLE work (
    id    INTEGER PRIMARY KEY,
    title TEXT NOT NULL CHECK (trim(title) <> ''),
    type  TEXT CHECK (type IN ('BOOK', 'COMIC', 'MANGA'))
);

CREATE TABLE work_author (
    work_id  INTEGER NOT NULL REFERENCES work (id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    name     TEXT    NOT NULL CHECK (trim(name) <> ''),
    PRIMARY KEY (work_id, position)
);

CREATE TABLE edition (
    id                   INTEGER PRIMARY KEY,
    work_id              INTEGER NOT NULL REFERENCES work (id),
    publisher            TEXT,
    language             TEXT,
    format               TEXT,
    isbn                 TEXT,
    series               TEXT,
    volume               INTEGER CHECK (volume >= 0),
    cover_path           TEXT,
    fallback_cover_color TEXT    NOT NULL
);

CREATE INDEX edition_work_id ON edition (work_id);
CREATE INDEX edition_isbn ON edition (isbn);

CREATE TABLE copy (
    id          INTEGER PRIMARY KEY,
    edition_id  INTEGER NOT NULL REFERENCES edition (id),
    acquired_on TEXT,
    notes       TEXT,
    created_at  TEXT    NOT NULL
);

CREATE INDEX copy_edition_id ON copy (edition_id);
