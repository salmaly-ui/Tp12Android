<?php
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    exit;
}

require_once __DIR__ . '/../services/LocationService.php';

$service = new Services\LocationService();
header('Content-Type: application/json');
echo json_encode(['data' => $service->findAll()]);