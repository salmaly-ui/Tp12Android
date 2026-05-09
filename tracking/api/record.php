<?php
header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['success' => false, 'message' => 'Method not allowed']);
    exit;
}

require_once __DIR__ . '/../services/LocationService.php';
require_once __DIR__ . '/../models/Coordinates.php';

use Services\LocationService;
use Models\Coordinates;

$lat = $_POST['lat'] ?? null;
$lng = $_POST['lng'] ?? null;
$time = $_POST['time'] ?? null;
$device = $_POST['device'] ?? null;

$clientIp = $_SERVER['REMOTE_ADDR'];

if ($lat === null || $lng === null || $time === null || $device === null) {
    http_response_code(400);
    echo json_encode(['success' => false, 'error' => 'Missing parameters', 'ip' => $clientIp]);
    exit;
}

try {
    $service = new LocationService();
    $coord = new Coordinates($lat, $lng, $time, $device);
    $service->save($coord);
    echo json_encode(['success' => true, 'ip' => $clientIp]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(['success' => false, 'error' => $e->getMessage()]);
}