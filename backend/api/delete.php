<?php
// Endpoint alternatif : DELETE /api/delete.php
$_SERVER['REQUEST_METHOD'] = 'DELETE';
require_once __DIR__ . '/favorites.php';
