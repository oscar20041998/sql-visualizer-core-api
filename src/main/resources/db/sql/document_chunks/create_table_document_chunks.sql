-- 1. Kích hoạt extension pgvector (bắt buộc để làm việc với Vector)
CREATE EXTENSION IF NOT EXISTS vector;

-- 2. Tạo bảng lưu trữ document_chunks
CREATE TABLE IF NOT EXISTS document_chunks (
                                               id VARCHAR(50) PRIMARY KEY,                  -- ID duy nhất cho mỗi chunk
    source_file VARCHAR(255) NOT NULL,          -- Tên file nguồn (.md)
    chunk_index INT NOT NULL,                   -- Thứ tự chunk trong file
    content TEXT NOT NULL,                      -- Nội dung chi tiết của chunk
    metadata JSONB,                             -- Thông tin bổ sung (section, page_anchor, char_length)
    embedding VECTOR(384),                      -- Kích thước 384 chiều (khớp với model BAAI/bge-small-en-v1.5)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
                             );

-- 3. Tạo HNSW Index cho cột embedding để tối ưu tốc độ tìm kiếm Vector (Cosine Distance)
CREATE INDEX IF NOT EXISTS idx_document_chunks_embedding
    ON document_chunks
    USING hnsw (embedding vector_cosine_ops);