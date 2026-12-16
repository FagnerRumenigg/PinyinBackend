-- The tones the user made and kept, besides those of the palette
CREATE TABLE custom_tone (
    id    INTEGER PRIMARY KEY,
    color TEXT NOT NULL UNIQUE
);
