<?php
namespace Config;

use PDO;
use PDOException;

class Database {
    private static $connection = null;
    
    public static function getConnection() {
        if (self::$connection === null) {
            try {
                $dsn = 'mysql:host=127.0.0.1;dbname=gps_tracker;charset=utf8mb4';
                self::$connection = new PDO($dsn, 'root', '');
                self::$connection->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
                self::$connection->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
            } catch (PDOException $e) {
                die('Database error: ' . $e->getMessage());
            }
        }
        return self::$connection;
    }
}