CREATE TABLE shelf (
    id          INTEGER PRIMARY KEY,
    name        TEXT NOT NULL CHECK (trim(name) <> ''),
    search_name TEXT NOT NULL UNIQUE
);

-- The levels of a shelf, numbered from 1 and with no limit of books on each
CREATE TABLE shelf_row (
    id       INTEGER PRIMARY KEY,
    shelf_id INTEGER NOT NULL REFERENCES shelf (id) ON DELETE CASCADE,
    position INTEGER NOT NULL CHECK (position >= 1),
    UNIQUE (shelf_id, position)
);

-- A copy is on one level at most: taking the level away leaves the copy without a shelf
CREATE TABLE shelf_copy (
    copy_id  INTEGER PRIMARY KEY REFERENCES copy (id),
    row_id   INTEGER NOT NULL REFERENCES shelf_row (id) ON DELETE CASCADE,
    position INTEGER NOT NULL CHECK (position >= 1)
);

CREATE INDEX shelf_copy_row_id ON shelf_copy (row_id, position);
