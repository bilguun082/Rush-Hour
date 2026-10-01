CREATE TABLE IF NOT EXISTS game_results (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    played_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    board_rows       INT NOT NULL,
    board_cols       INT NOT NULL,
    winner           VARCHAR(20) NOT NULL,
    total_moves      INT NOT NULL,
    duration_seconds INT
);
