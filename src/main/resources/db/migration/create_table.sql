CREATE TABLE image_archive (
    id BIGSERIAL PRIMARY KEY,
    rating INT,
    full_name VARCHAR(255),
    date DATE,
    image_data BYTEA
);