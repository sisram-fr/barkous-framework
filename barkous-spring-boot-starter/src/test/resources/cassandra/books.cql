CREATE KEYSPACE IF NOT EXISTS barkous
    WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

CREATE TABLE IF NOT EXISTS barkous.books (
    id text PRIMARY KEY,
    title text,
    pages int,
    published date,
    genre text,
    available boolean,
    summary text
);

CREATE INDEX IF NOT EXISTS books_title ON barkous.books (title) USING 'sai';
CREATE INDEX IF NOT EXISTS books_pages ON barkous.books (pages) USING 'sai';
CREATE INDEX IF NOT EXISTS books_published ON barkous.books (published) USING 'sai';
CREATE INDEX IF NOT EXISTS books_genre ON barkous.books (genre) USING 'sai';
CREATE INDEX IF NOT EXISTS books_available ON barkous.books (available) USING 'sai';

CREATE TABLE IF NOT EXISTS barkous.editions (
    year int PRIMARY KEY,
    title text
);
