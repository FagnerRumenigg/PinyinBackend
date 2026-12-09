-- A loan is never deleted: once closed, it stays in the history.
CREATE TABLE loan (
    id               INTEGER PRIMARY KEY,
    copy_id          INTEGER NOT NULL REFERENCES copy (id),
    recipient        TEXT    NOT NULL,
    search_recipient TEXT    NOT NULL,
    lent_on          TEXT    NOT NULL,
    due_on           TEXT,
    note             TEXT,
    closed_on        TEXT,
    outcome          TEXT CHECK (outcome IN ('RETURNED', 'NOT_RETURNED')),
    return_note      TEXT,
    CHECK ((closed_on IS NULL) = (outcome IS NULL))
);

CREATE INDEX loan_copy_id ON loan (copy_id);

-- A copy can only be with one person at a time
CREATE UNIQUE INDEX loan_open ON loan (copy_id) WHERE closed_on IS NULL;
