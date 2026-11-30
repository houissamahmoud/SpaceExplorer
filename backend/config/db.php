<?php
/**
 * Configuration de la connexion PDO à MySQL pour WAMP Server
 */
class Database {
    private string $host = "localhost";
    private string $db_name = "space_explorer";
    private string $username = "root";
    private string $password = ""; // Mot de passe par défaut sur WAMP (vide)
    private ?PDO $conn = null;

    public function getConnection(): ?PDO {
        if ($this->conn !== null) {
            return $this->conn;
        }

        try {
            $dsn = "mysql:host=" . $this->host . ";charset=utf8mb4";
            $pdo = new PDO($dsn, $this->username, $this->password, [
                PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                PDO::ATTR_EMULATE_PREPARES => false
            ]);

            // Créer automatiquement la base et la table si elles n'existent pas encore
            $pdo->exec("CREATE DATABASE IF NOT EXISTS `{$this->db_name}` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            $pdo->exec("USE `{$this->db_name}`");
            $pdo->exec("
                CREATE TABLE IF NOT EXISTS `favorites` (
                    `id` INT AUTO_INCREMENT PRIMARY KEY,
                    `nasa_id` VARCHAR(100) NOT NULL,
                    `item_type` VARCHAR(50) NOT NULL COMMENT 'Planet ou Asteroid',
                    `name` VARCHAR(255) NOT NULL,
                    `description` TEXT NOT NULL,
                    `image_url` TEXT NULL,
                    `note` TEXT NULL,
                    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            ");

            $this->conn = $pdo;
        } catch (PDOException $exception) {
            http_response_code(500);
            echo json_encode([
                "success" => false,
                "message" => "Erreur de connexion MySQL : " . $exception->getMessage(),
                "data" => null
            ], JSON_UNESCAPED_UNICODE);
            exit();
        }

        return $this->conn;
    }
}
