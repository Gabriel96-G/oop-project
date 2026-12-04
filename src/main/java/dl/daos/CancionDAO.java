package dl.daos;

import bl.entities.Cancion;
import dl.Connector;
import java.sql.*;

public class CancionDAO {

    public void guardar(Cancion cancion) throws SQLException {
        if (cancion.getId() != 0) {
            throw new IllegalStateException("La canción ya fue guardada");
        }
        if (cancion.getFechaLanzamiento() == null) {
            throw new IllegalArgumentException("La fecha de lanzamiento es requerida");
        }

        String sql = "INSERT INTO canciones (nombre, genero, artista, compositor, "
                + "fecha_lanzamiento, album, caratula, precio) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"; // se rellenan con setString, setDate, etc. Así se evita pegar texto directo en el SQL.

        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { // le pide a MySQL el ID que acaba de generar. Con asignarId se pasa a canción y cumple lo de conservar el ID de MySQL.
            sentencia.setString(1, cancion.getNombre());
            sentencia.setString(2, cancion.getGenero());
            sentencia.setString(3, cancion.getArtista());
            sentencia.setString(4, cancion.getCompositor());
            sentencia.setDate(5, Date.valueOf(cancion.getFechaLanzamiento()));
            sentencia.setString(6, cancion.getAlbum());
            sentencia.setString(7, cancion.getCaratula());
            sentencia.setBigDecimal(8, cancion.getPrecio());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("MySQL no devolvió el ID de la canción");
                }
                cancion.asignarId(claves.getInt(1));
            }
        }
    }
}