# Aplicación musical - POO

Proyecto Java de un servicio de música por consola.

## Requisitos

- JDK 21 y MySQL 8.
- Driver JDBC incluido en `lib/`.

## Configuración y ejecución

1. Ejecutar `docs/sql/database.sql` en MySQL.
2. Copiar `DB.properties.example` como `DB.properties` y completar el usuario y la contraseña de MySQL. Este archivo no se sube a Git.
3. Abrir el proyecto en VS Code y ejecutar `src/main/java/ui/Main.java` con **Run Java**.

La configuración de Java para VS Code está en `.vscode/settings.json`.

## Estado de integración

Cuentas, contraseñas, recargas y compras tienen persistencia. Falta integrar las tablas y los DAO de canciones, listas y calificaciones. El bloque `docs/sql/compras.sql` debe ejecutarse después de crear la tabla `canciones`. El inicio de sesión de usuarios requiere esas tablas.

La reproducción actual es simulada; falta implementar audio real para la entrega final.

El UML está en `docs/uml/Diagrama_UML.drawio.pdf` y su versión editable en `docs/uml/Diagrama_UML.drawio`.
