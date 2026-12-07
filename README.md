# Aplicación musical - Programación Orientada a Objetos

Proyecto académico en Java, con interfaz de consola, arquitectura por capas y persistencia mediante MySQL y JDBC.

## Requisitos

- JDK 21 o superior (el proyecto se probó también con JDK 26).
- MySQL 8.
- Driver JDBC incluido en `lib/mysql-connector-j-26.10.0.jar`.
- IntelliJ IDEA o un entorno Java compatible.

## Preparación de la base de datos

1. Ejecutar el script `docs/sql/database.sql` en MySQL para crear la base de datos y sus tablas.
2. Copiar `DB.properties.example` a `DB.properties` en la raíz del proyecto.
3. Configurar en `DB.properties` el acceso local a MySQL. No subir este archivo ni contraseñas a Git.

## Ejecución

1. Abrir la carpeta del proyecto en IntelliJ IDEA.
2. Configurar el JDK y agregar el controlador JDBC ubicado en `lib/` a las bibliotecas del proyecto.
3. Compilar el proyecto.
4. Ejecutar la clase `ui.Main`.

También se incluye `.vscode/settings.json` para quienes usan VS Code.

## Arquitectura

- `ui`: menú y punto de entrada; recibe entradas y muestra resultados.
- `tl.Controller`: coordina las llamadas del menú, búsquedas, listas y reproductor con la lógica de negocio.
- `bl.entities`: cuentas, canciones y listas de reproducción.
- `bl.logic`: servicios de cuentas, compras, canciones, calificaciones, listas y reproducción.
- `dl` / `dl.daos`: conexión JDBC y persistencia.
- `bl.exceptions` y `utils`: excepciones y utilidades.

## Funcionalidades integradas

- Registro e inicio de sesión de administradores y usuarios.
- Permisos de administrador para registrar canciones desde el menú y validación en el controlador.
- Catálogo, búsqueda y clasificaciones Top 3.
- Compras, recargas de saldo y calificaciones.
- Creación, consulta, búsqueda y edición del contenido de listas de reproducción.
- Cola de canciones, muestra gratuita y reproducción simulada desde consola.
- Persistencia de cuentas, canciones, compras, calificaciones y listas en MySQL.

La reproducción es **simulada en consola**: el proyecto no reproduce archivos de audio reales. La cola de reproducción permanece en memoria durante cada sesión de usuario; no se almacena en MySQL.

## Pruebas y diagramas

Se realizaron pruebas manuales de inicio de sesión, catálogo, compras, listas, cola de reproducción, búsqueda de listas (opción 14) y eliminación de una canción de una lista (opción 16). Estas pruebas no sustituyen una suite automatizada completa.

- Diagrama editable y organizado en 7 pestañas: `docs/uml/Diagrama_UML.drawio`.
- Diagrama UML final en PDF vectorial de 7 páginas: `docs/uml/Diagrama_UML_final.pdf`. Las primeras seis páginas separan áreas para facilitar la lectura; la séptima conserva el diagrama integral y todas sus relaciones y multiplicidades.
- Los demás archivos PDF UML de la carpeta corresponden a avances anteriores.

El proyecto es grupal. Antes de fusionar cambios adicionales, revisar el Pull Request correspondiente.
