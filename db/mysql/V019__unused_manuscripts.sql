CREATE TABLE IF NOT EXISTS lw_unused_manuscript (
 workspace_id CHAR(36) NOT NULL,
 id CHAR(36) NOT NULL,
 title VARCHAR(300) NOT NULL,
 writer VARCHAR(300) NOT NULL,
 written_at DATE NOT NULL,
 journals TEXT NOT NULL,
 cost_cents BIGINT NOT NULL,
 reason TEXT NOT NULL,
 notes TEXT NOT NULL,
 status VARCHAR(20) NOT NULL,
 version BIGINT NOT NULL,
 created_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 PRIMARY KEY (workspace_id,id),
 CONSTRAINT fk_unused_workspace FOREIGN KEY (workspace_id) REFERENCES lw_workspace(id),
 CONSTRAINT ck_unused_cost CHECK (cost_cents >= 0 AND cost_cents <= 100000000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
