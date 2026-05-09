<?php
namespace Models;

class Coordinates {
    private $id;
    private $latitude;
    private $longitude;
    private $timestamp;
    private $deviceIdentifier;
    
    public function __construct($latitude, $longitude, $timestamp, $deviceIdentifier, $id = null) {
        $this->latitude = (float)$latitude;
        $this->longitude = (float)$longitude;
        $this->timestamp = $timestamp;
        $this->deviceIdentifier = $deviceIdentifier;
        $this->id = $id;
    }
    
    public function getLatitude() { return $this->latitude; }
    public function getLongitude() { return $this->longitude; }
    public function getTimestamp() { return $this->timestamp; }
    public function getDeviceIdentifier() { return $this->deviceIdentifier; }
    public function getId() { return $this->id; }
}