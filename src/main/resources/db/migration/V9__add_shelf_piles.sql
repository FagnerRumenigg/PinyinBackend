-- On a level, the books may be stacked in piles: this marks the copy that begins one
ALTER TABLE shelf_copy ADD COLUMN starts_pile BOOLEAN NOT NULL DEFAULT 0;
