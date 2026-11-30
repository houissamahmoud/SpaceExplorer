<?php
/**
 * API REST Favorites - CRUD complet pour SpaceExplorer
 * Supporte :
 *  - GET    : Récupérer tous les favoris (ou un par ?id=)
 *  - POST   : Ajouter un favori
 *  - PUT    : Mettre à jour la note d'un favori
 *  - DELETE : Supprimer un favori (?id= ou via corps JSON)
 */

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With");

// Gestion de la requête pre-flight OPTIONS pour CORS
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

require_once __DIR__ . "/../config/db.php";

$database = new Database();
$db = $database->getConnection();

$method = $_SERVER['REQUEST_METHOD'];

switch ($method) {
    case 'GET':
        handleGet($db);
        break;
    case 'POST':
        handlePost($db);
        break;
    case 'PUT':
        handlePut($db);
        break;
    case 'DELETE':
        handleDelete($db);
        break;
    default:
        http_response_code(405);
        echo json_encode([
            "success" => false,
            "message" => "Méthode non autorisée ($method). Utilisez GET, POST, PUT ou DELETE.",
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
        break;
}

/**
 * GET - Récupérer les favoris
 */
function handleGet(PDO $db): void {
    try {
        if (isset($_GET['id']) && is_numeric($_GET['id'])) {
            $id = intval($_GET['id']);
            $stmt = $db->prepare("SELECT * FROM favorites WHERE id = :id LIMIT 1");
            $stmt->execute([':id' => $id]);
            $item = $stmt->fetch();

            if ($item) {
                http_response_code(200);
                echo json_encode([
                    "success" => true,
                    "message" => "Favori trouvé",
                    "data" => $item
                ], JSON_UNESCAPED_UNICODE);
            } else {
                http_response_code(404);
                echo json_encode([
                    "success" => false,
                    "message" => "Favori introuvable avec l'ID $id",
                    "data" => null
                ], JSON_UNESCAPED_UNICODE);
            }
            return;
        }

        // Récupérer tous les favoris triés par date décroissante
        $stmt = $db->query("SELECT * FROM favorites ORDER BY created_at DESC");
        $favorites = $stmt->fetchAll();

        http_response_code(200);
        echo json_encode([
            "success" => true,
            "message" => "Liste des favoris récupérée avec succès (" . count($favorites) . " éléments)",
            "data" => $favorites
        ], JSON_UNESCAPED_UNICODE);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode([
            "success" => false,
            "message" => "Erreur lors de la lecture des favoris : " . $e->getMessage(),
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
    }
}

/**
 * POST - Ajouter un favori
 */
function handlePost(PDO $db): void {
    $rawInput = file_get_contents("php://input");
    $data = json_decode($rawInput, true);

    if (!$data) {
        $data = $_POST;
    }

    $nasa_id = trim($data['nasa_id'] ?? '');
    $item_type = trim($data['item_type'] ?? '');
    $name = trim($data['name'] ?? '');
    $description = trim($data['description'] ?? '');
    $image_url = trim($data['image_url'] ?? '');
    $note = isset($data['note']) ? trim($data['note']) : null;

    if (empty($nasa_id) || empty($item_type) || empty($name)) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "Champs obligatoires manquants (nasa_id, item_type, name requis)",
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
        return;
    }

    try {
        // Vérifier si l'élément existe déjà pour éviter les doublons
        $checkStmt = $db->prepare("SELECT id FROM favorites WHERE nasa_id = :nasa_id AND item_type = :item_type LIMIT 1");
        $checkStmt->execute([':nasa_id' => $nasa_id, ':item_type' => $item_type]);
        $existing = $checkStmt->fetch();

        if ($existing) {
            // Mettre à jour la note si elle est fournie
            if ($note !== null) {
                $upStmt = $db->prepare("UPDATE favorites SET note = :note WHERE id = :id");
                $upStmt->execute([':note' => $note, ':id' => $existing['id']]);
            }
            $stmt = $db->prepare("SELECT * FROM favorites WHERE id = :id");
            $stmt->execute([':id' => $existing['id']]);
            $item = $stmt->fetch();

            http_response_code(200);
            echo json_encode([
                "success" => true,
                "message" => "Cet élément était déjà dans vos favoris (note mise à jour)",
                "data" => $item
            ], JSON_UNESCAPED_UNICODE);
            return;
        }

        $stmt = $db->prepare("
            INSERT INTO favorites (nasa_id, item_type, name, description, image_url, note)
            VALUES (:nasa_id, :item_type, :name, :description, :image_url, :note)
        ");

        $stmt->execute([
            ':nasa_id' => $nasa_id,
            ':item_type' => $item_type,
            ':name' => $name,
            ':description' => $description,
            ':image_url' => $image_url,
            ':note' => $note
        ]);

        $insertedId = $db->lastInsertId();
        $fetchStmt = $db->prepare("SELECT * FROM favorites WHERE id = :id");
        $fetchStmt->execute([':id' => $insertedId]);
        $newFavorite = $fetchStmt->fetch();

        http_response_code(201);
        echo json_encode([
            "success" => true,
            "message" => "Favori ajouté avec succès !",
            "data" => $newFavorite
        ], JSON_UNESCAPED_UNICODE);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode([
            "success" => false,
            "message" => "Erreur lors de l'ajout du favori : " . $e->getMessage(),
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
    }
}

/**
 * PUT - Modifier un favori (note ou informations)
 */
function handlePut(PDO $db): void {
    $rawInput = file_get_contents("php://input");
    $data = json_decode($rawInput, true);

    if (!$data) {
        parse_str($rawInput, $data);
    }

    $id = isset($data['id']) ? intval($data['id']) : (isset($_GET['id']) ? intval($_GET['id']) : 0);

    if ($id <= 0) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "ID valide du favori obligatoire pour la modification",
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
        return;
    }

    $note = isset($data['note']) ? trim($data['note']) : null;

    try {
        // Vérifier l'existence
        $checkStmt = $db->prepare("SELECT * FROM favorites WHERE id = :id");
        $checkStmt->execute([':id' => $id]);
        $current = $checkStmt->fetch();

        if (!$current) {
            http_response_code(404);
            echo json_encode([
                "success" => false,
                "message" => "Favori introuvable avec l'ID $id",
                "data" => null
            ], JSON_UNESCAPED_UNICODE);
            return;
        }

        $stmt = $db->prepare("UPDATE favorites SET note = :note WHERE id = :id");
        $stmt->execute([
            ':note' => $note,
            ':id' => $id
        ]);

        $fetchStmt = $db->prepare("SELECT * FROM favorites WHERE id = :id");
        $fetchStmt->execute([':id' => $id]);
        $updatedFavorite = $fetchStmt->fetch();

        http_response_code(200);
        echo json_encode([
            "success" => true,
            "message" => "Note du favori mise à jour avec succès !",
            "data" => $updatedFavorite
        ], JSON_UNESCAPED_UNICODE);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode([
            "success" => false,
            "message" => "Erreur lors de la mise à jour du favori : " . $e->getMessage(),
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
    }
}

/**
 * DELETE - Supprimer un favori
 */
function handleDelete(PDO $db): void {
    $rawInput = file_get_contents("php://input");
    $data = json_decode($rawInput, true);

    $id = 0;
    if (isset($_GET['id']) && is_numeric($_GET['id'])) {
        $id = intval($_GET['id']);
    } elseif (!empty($data['id']) && is_numeric($data['id'])) {
        $id = intval($data['id']);
    }

    if ($id <= 0) {
        http_response_code(400);
        echo json_encode([
            "success" => false,
            "message" => "ID valide du favori obligatoire pour la suppression",
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
        return;
    }

    try {
        // Vérifier si le favori existe
        $checkStmt = $db->prepare("SELECT * FROM favorites WHERE id = :id");
        $checkStmt->execute([':id' => $id]);
        $existing = $checkStmt->fetch();

        if (!$existing) {
            http_response_code(404);
            echo json_encode([
                "success" => false,
                "message" => "Favori introuvable avec l'ID $id",
                "data" => null
            ], JSON_UNESCAPED_UNICODE);
            return;
        }

        $stmt = $db->prepare("DELETE FROM favorites WHERE id = :id");
        $stmt->execute([':id' => $id]);

        http_response_code(200);
        echo json_encode([
            "success" => true,
            "message" => "Favori supprimé avec succès !",
            "data" => ["id" => $id, "name" => $existing['name']]
        ], JSON_UNESCAPED_UNICODE);

    } catch (PDOException $e) {
        http_response_code(500);
        echo json_encode([
            "success" => false,
            "message" => "Erreur lors de la suppression du favori : " . $e->getMessage(),
            "data" => null
        ], JSON_UNESCAPED_UNICODE);
    }
}
