-- A wish is a book the owner wants to buy. It is not part of the library until it is acquired.
CREATE TABLE wish (
    id              INTEGER PRIMARY KEY,
    title           TEXT NOT NULL CHECK (trim(title) <> ''),
    search_title    TEXT NOT NULL,
    desired_edition TEXT CHECK (desired_edition IN ('ANY', 'ILLUSTRATED')),
    link            TEXT,
    note            TEXT,
    cover_color     TEXT NOT NULL,
    status          TEXT NOT NULL CHECK (status IN ('PENDING', 'FULFILLED', 'ABANDONED')),
    created_at      TEXT NOT NULL,
    copy_id         INTEGER REFERENCES copy (id),
    CHECK ((status = 'FULFILLED') = (copy_id IS NOT NULL))
);

CREATE TABLE wish_author (
    wish_id  INTEGER NOT NULL REFERENCES wish (id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    name     TEXT    NOT NULL CHECK (trim(name) <> ''),
    PRIMARY KEY (wish_id, position)
);

CREATE INDEX wish_status ON wish (status);

-- A copy comes from at most one wish
CREATE UNIQUE INDEX wish_copy ON wish (copy_id) WHERE copy_id IS NOT NULL;
