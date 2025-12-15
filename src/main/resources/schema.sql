-- Drop existing types if needed (for clean setup)
DROP TYPE IF EXISTS genre_type CASCADE;
DROP TYPE IF EXISTS book_status_type CASCADE;

-- Create ENUM types
CREATE TYPE genre_type AS ENUM (
    'FICTION', 'NON_FICTION', 'SCIENCE', 'FANTASY',
    'MYSTERY', 'BIOGRAPHY', 'HISTORY', 'CHILDREN',
    'ROMANCE', 'THRILLER', 'HORROR', 'ADVENTURE',
    'POETRY', 'DRAMA', 'COMPUTER_SCIENCE'
);

CREATE TYPE book_status_type AS ENUM (
    'AVAILABLE', 'BORROWED', 'RESERVED', 'UNDER_REPAIR', 'LOST'
);

-- Authors table
CREATE TABLE IF NOT EXISTS authors (
    author_id INTEGER PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birth_date DATE NOT NULL,
    nationality VARCHAR(100),
    is_alive BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Publishers table
CREATE TABLE IF NOT EXISTS publishers (
    publisher_id INTEGER PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    street VARCHAR(200),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    foundation_date DATE,
    published_books_count INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Books table
CREATE TABLE IF NOT EXISTS books (
    isbn BIGINT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    publication_date DATE NOT NULL,
    genre genre_type NOT NULL,
    publisher_street VARCHAR(200),
    publisher_city VARCHAR(100),
    publisher_postal_code VARCHAR(20),
    keywords TEXT[],
    author_id INTEGER REFERENCES authors(author_id),
    publisher_id INTEGER,
    status book_status_type NOT NULL DEFAULT 'AVAILABLE',
    price DECIMAL(10,2) NOT NULL,
    page_count INTEGER NOT NULL CHECK (page_count > 0),
    language VARCHAR(50) NOT NULL,
    is_best_seller BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Readers table
CREATE TABLE IF NOT EXISTS readers (
    reader_id INTEGER PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    birth_date DATE NOT NULL,
    street VARCHAR(200),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    email VARCHAR(200) UNIQUE,
    phone_number VARCHAR(50),
    registration_date DATE NOT NULL,
    preferences TEXT[],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Library cards table
CREATE TABLE IF NOT EXISTS library_cards (
    card_number VARCHAR(50) PRIMARY KEY,
    reader_id INTEGER REFERENCES readers(reader_id) ON DELETE CASCADE,
    issue_date DATE NOT NULL,
    expiration_date DATE NOT NULL,
    card_type VARCHAR(50) NOT NULL,
    max_books_allowed INTEGER NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_books_genre ON books(genre);
CREATE INDEX IF NOT EXISTS idx_books_status ON books(status);
CREATE INDEX IF NOT EXISTS idx_books_author ON books(author_id);
CREATE INDEX IF NOT EXISTS idx_books_title ON books USING gin(to_tsvector('russian', title));
CREATE INDEX IF NOT EXISTS idx_books_keywords ON books USING gin(keywords);
CREATE INDEX IF NOT EXISTS idx_readers_email ON readers(email);

-- Function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Trigger for books table
CREATE TRIGGER update_books_updated_at BEFORE UPDATE ON books
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Views for statistics
CREATE OR REPLACE VIEW book_statistics AS
SELECT
    genre,
    COUNT(*) as total_books,
    AVG(price) as avg_price,
    AVG(page_count) as avg_pages,
    COUNT(*) FILTER (WHERE is_best_seller = true) as bestsellers_count
FROM books
GROUP BY genre;

CREATE OR REPLACE VIEW status_distribution AS
SELECT
    status,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / SUM(COUNT(*)) OVER (), 2) as percentage
FROM books
GROUP BY status;
