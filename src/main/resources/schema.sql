CREATE TABLE IF NOT EXISTS game_results (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    played_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    board_name       VARCHAR(100),
    board_rows       INT NOT NULL,
    board_cols       INT NOT NULL,
    winner           VARCHAR(50) NOT NULL,
    total_moves      INT NOT NULL,
    duration_seconds INT
);

CREATE TABLE IF NOT EXISTS boards (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    rows        INT NOT NULL,
    cols        INT NOT NULL,
    config_json TEXT NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
