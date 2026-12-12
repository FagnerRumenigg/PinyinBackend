-- The normalized text that the searches and the ordering by title read
CREATE INDEX work_search_title ON work (search_title);
CREATE INDEX edition_search_series ON edition (search_series);
CREATE INDEX loan_search_recipient ON loan (search_recipient);
CREATE INDEX wish_search_title ON wish (search_title);
