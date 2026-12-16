-- The place of the copy in the order the user made for the collection; null while never ordered
ALTER TABLE collection_copy ADD COLUMN position INTEGER;
