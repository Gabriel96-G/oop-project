-- Integrar despues de CREATE TABLE canciones de Sil en database.sql.
USE oop_music;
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
