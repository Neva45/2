CREATE TABLE media_files (
    id BIGSERIAL PRIMARY KEY,
    server_file_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(255) NOT NULL,
    size BIGINT NOT NULL,
    original_name VARCHAR(255),
    uploaded_at TIMESTAMP
);