<?php
namespace Services;

use Models\Coordinates;
use Config\Database;
use Contracts\RepositoryInterface;
use PDO;

class LocationService implements RepositoryInterface {
    private $db;
    
    public function __construct() {
        $this->db = Database::getConnection();
    }
    
    public function save($coordinates) {
        $sql = "INSERT INTO locations (lat, lng, recorded_at, device_id) VALUES (:lat, :lng, :recorded_at, :device_id)";
        $stmt = $this->db->prepare($sql);
        return $stmt->execute([
            ':lat' => $coordinates->getLatitude(),
            ':lng' => $coordinates->getLongitude(),
            ':recorded_at' => $coordinates->getTimestamp(),
            ':device_id' => $coordinates->getDeviceIdentifier()
        ]);
    }
    
    public function findAll() {
        $sql = "SELECT * FROM locations ORDER BY recorded_at DESC";
        $stmt = $this->db->prepare($sql);
        $stmt->execute();
        return $stmt->fetchAll();
    }
}