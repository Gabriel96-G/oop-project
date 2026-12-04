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

CREATE TABLE IF NOT EXISTS canciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    genero VARCHAR(60),
    artista VARCHAR(100) NOT NULL,
    compositor VARCHAR(100),
    fecha_lanzamiento DATE NOT NULL,
    album VARCHAR(100),
    caratula VARCHAR(255),
    precio DECIMAL(5,2) NOT NULL,
    CHECK (precio >= 0)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS calificaciones (
    usuario_id INT NOT NULL,
    cancion_id INT NOT NULL,
    nota DECIMAL(2,1) NOT NULL,
    PRIMARY KEY (usuario_id, cancion_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(cuenta_id),
    FOREIGN KEY (cancion_id) REFERENCES canciones(id),
    CHECK (nota >= 0.0 AND nota <= 5.0)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS listas_reproduccion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    fecha_creacion DATE NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(cuenta_id),
    UNIQUE (usuario_id, nombre)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lista_canciones (
    lista_id INT NOT NULL,
    cancion_id INT NOT NULL,
    PRIMARY KEY (lista_id, cancion_id),
    FOREIGN KEY (lista_id) REFERENCES listas_reproduccion(id) ON DELETE CASCADE,
    FOREIGN KEY (cancion_id) REFERENCES canciones(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS compras (
    usuario_id INT NOT NULL,
    cancion_id INT NOT NULL,
    fecha_compra DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    precio_pagado DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (usuario_id, cancion_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(cuenta_id),
    FOREIGN KEY (cancion_id) REFERENCES canciones(id),
    CHECK (precio_pagado >= 0)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS compras (
                                       usuario_id INT NOT NULL,
                                       cancion_id INT NOT NULL,
                                       fecha_compra DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                       precio_pagado DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (usuario_id, cancion_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(cuenta_id),
    FOREIGN KEY (cancion_id) REFERENCES canciones(id),
    CHECK (precio_pagado >= 0)
    ) ENGINE=InnoDB;

