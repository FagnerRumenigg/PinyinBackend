CREATE TABLE collection (
    id          INTEGER PRIMARY KEY,
    name        TEXT NOT NULL CHECK (trim(name) <> ''),
    search_name TEXT NOT NULL UNIQUE,
    description TEXT
);

-- A copy can be in several collections, but only once in each
CREATE TABLE collection_copy (
    collection_id INTEGER NOT NULL REFERENCES collection (id) ON DELETE CASCADE,
    copy_id       INTEGER NOT NULL REFERENCES copy (id),
    PRIMARY KEY (collection_id, copy_id)
);

CREATE INDEX collection_copy_copy_id ON collection_copy (copy_id);
