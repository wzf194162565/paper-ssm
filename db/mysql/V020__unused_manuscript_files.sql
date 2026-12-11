CREATE TABLE IF NOT EXISTS lw_unused_manuscript_file (
 id CHAR(36) NOT NULL,
 workspace_id CHAR(36) NOT NULL,
 paper_id CHAR(36) NOT NULL COMMENT 'Unused manuscript inventory record ID',
 filename VARCHAR(200) NOT NULL,
 size_bytes BIGINT NOT NULL,
 sha256 CHAR(64) NOT NULL,
 revision BIGINT NOT NULL,
 note VARCHAR(1000) NOT NULL DEFAULT '',
 purpose VARCHAR(20) NOT NULL DEFAULT 'manuscript',
 transaction_id CHAR(36) NULL,
 uploaded_by VARCHAR(300) NOT NULL DEFAULT '',
 uploaded_at DATETIME(6) NOT NULL,
 PRIMARY KEY (id),
 UNIQUE KEY uk_unused_file_revision (workspace_id,paper_id,revision),
 CONSTRAINT fk_unused_file_parent FOREIGN KEY (workspace_id,paper_id) REFERENCES lw_unused_manuscript(workspace_id,id) ON DELETE CASCADE,
 CONSTRAINT ck_unused_file_size CHECK (size_bytes > 0 AND size_bytes <= 209715200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
