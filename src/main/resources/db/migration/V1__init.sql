-- Flyway migration: initial schema for products
CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    external_id VARCHAR(64),
    title TEXT NOT NULL,
    vendor TEXT,
    price NUMERIC(12,2),
    variants JSONB DEFAULT '[]'::jsonb
);

CREATE INDEX IF NOT EXISTS idx_products_external_id ON products(external_id);
CREATE INDEX IF NOT EXISTS idx_products_title ON products USING gin (to_tsvector('english', title));
