-- A copy that leaves the collection is never deleted. The record stays after it is restored.
CREATE TABLE copy_removal (
    id          INTEGER PRIMARY KEY,
    copy_id     INTEGER NOT NULL REFERENCES copy (id),
    removed_on  TEXT    NOT NULL,
    reason      TEXT CHECK (reason IN ('DONATED', 'SOLD', 'LOST')),
    note        TEXT,
    restored_at TEXT
);

CREATE INDEX copy_removal_copy_id ON copy_removal (copy_id);

-- A copy can only be out of the collection once at a time
CREATE UNIQUE INDEX copy_removal_open ON copy_removal (copy_id) WHERE restored_at IS NULL;
