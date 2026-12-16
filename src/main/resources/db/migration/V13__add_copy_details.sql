ALTER TABLE copy ADD COLUMN condition TEXT CHECK (condition IN ('NEW', 'VERY_GOOD', 'GOOD', 'FAIR', 'DAMAGED'));
ALTER TABLE copy ADD COLUMN location TEXT;
-- The price paid, in cents, so that no value is rounded
ALTER TABLE copy ADD COLUMN price_cents INTEGER CHECK (price_cents >= 0);
