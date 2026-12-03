CREATE DATABASE IF NOT EXISTS oop_music CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE oop_music;

CREATE TABLE IF NOT EXISTS cuentas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    correo VARCHAR(254) NOT NULL UNIQUE,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasenia_hash VARCHAR(255) NOT NULL,
    rol ENUM('USUARIO','ADMINISTRADOR') NOT NULL,
    administrador_unico TINYINT GENERATED ALWAYS AS
        (CASE WHEN rol = 'ADMINISTRADOR' THEN 1 ELSE NULL END) STORED,
    UNIQUE (administrador_unico)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
    cuenta_id INT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    nacionalidad VARCHAR(60) NOT NULL,
    cedula VARCHAR(30) NOT NULL,
    avatar VARCHAR(255) NOT NULL,
    saldo DECIMAL(10,2) NOT NULL DEFAULT 4.99,
    FOREIGN KEY (cuenta_id) REFERENCES cuentas(id),
    CHECK (saldo >= 0)
) ENGINE=InnoDB;
