<?php
/**
 * Point d'entrée racine de l'API SpaceExplorer
 * Permet de tester rapidement que WAMP fonctionne
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

echo json_encode([
    "success" => true,
    "service" => "SpaceExplorer WAMP Backend API",
    "version" => "1.0",
    "status" => "running",
    "endpoints" => [
        "GET /api/favorites.php" => "Récupérer tous les favoris",
        "POST /api/favorites.php" => "Ajouter un favori (nasa_id, item_type, name, description, image_url, note)",
        "PUT /api/favorites.php" => "Modifier la note d'un favori (id, note)",
        "DELETE /api/favorites.php?id=X" => "Supprimer un favori par ID"
    ]
], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
