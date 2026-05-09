# Application de Localisation GPS

## Description
Application Android qui permet de :
- Capturer des positions GPS
- Les envoyer à un serveur PHP/MySQL
- Visualiser les positions sur une carte OpenStreetMap


## demo 



https://github.com/user-attachments/assets/fb6e37fd-fb1d-4de9-bad3-648cfe834584


## Prérequis

### Serveur (XAMPP/WAMP/LAMP)
- PHP 7+
- MySQL 5.7+
- Apache

### Téléphone/Émulateur
- Android 6.0+
- GPS activé
- Même réseau Wi-Fi que le serveur

## Installation

### 1. Base de données
```sql
CREATE DATABASE gps_tracker;
USE gps_tracker;

CREATE TABLE locations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    lat DOUBLE NOT NULL,
    lng DOUBLE NOT NULL,
    recorded_at DATETIME NOT NULL,
    device_id VARCHAR(20) NOT NULL
);
