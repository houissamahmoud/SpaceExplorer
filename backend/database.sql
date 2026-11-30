-- ========================================================
-- SpaceExplorer - Base de données MySQL pour WAMP Server
-- Base : space_explorer
-- Table : favorites
-- ========================================================

CREATE DATABASE IF NOT EXISTS `space_explorer`
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE `space_explorer`;

-- Suppression de la table existante si nécessaire
DROP TABLE IF EXISTS `favorites`;

-- Création de la table favorites
CREATE TABLE `favorites` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `nasa_id` VARCHAR(100) NOT NULL,
    `item_type` VARCHAR(50) NOT NULL COMMENT 'Planet ou Asteroid',
    `name` VARCHAR(255) NOT NULL,
    `description` TEXT NOT NULL,
    `image_url` TEXT NULL,
    `note` TEXT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertion de données de démonstration initiales
INSERT INTO `favorites` (`nasa_id`, `item_type`, `name`, `description`, `image_url`, `note`) VALUES
('mars', 'Planet', 'Mars', 'Mars, the Red Planet, features Olympus Mons and Valles Marineris. Thin CO2 atmosphere.', '🔴', 'Objectif de la prochaine mission habitée'),
('jupiter', 'Planet', 'Jupiter', 'Jupiter is the largest planet in the Solar System — more than twice as massive as all other planets combined.', '🟤', 'Magnifique planète avec sa grande tache rouge'),
('99942', 'Asteroid', '99942 Apophis', 'Potentially hazardous asteroid with a very close approach expected in 2029.', '☄️', 'Passage très proche prévu en avril 2029');
