CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE users (
   id SERIAL PRIMARY KEY,
   username TEXT UNIQUE NOT NULL,
   password_hash TEXT NOT NULL
);

CREATE TABLE document_chunks (
     id SERIAL PRIMARY KEY,
     user_id INT REFERENCES users(id),
     doc_name TEXT,
     chunk_index INT,
     content TEXT,
     embedding vector(1536)
);
