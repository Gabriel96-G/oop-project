package dl.daos;

import bl.entities.Cancion;
import dl.Connector;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class CalificacionDAO {

    public void guardar(int usuarioId, int cancionId, BigDecimal nota) throws SQLException { // inserta la nota, si ya existía la reemplaza
        String sql = "INSERT INTO calificaciones (usuario_id, cancion_id, nota) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nota = VALUES(nota)";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, usuarioId);
            sentencia.setInt(2, cancionId);
            sentencia.setBigDecimal(3, nota);
            sentencia.executeUpdate();
        }
    }

    public void cargarCalificacion(Cancion cancion) throws SQLException { // trae el promedio y la cantidad de 1 canción
        String sql = "SELECT AVG(nota) AS promedio, COUNT(*) AS cantidad "
                + "FROM calificaciones WHERE cancion_id = ?";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, cancion.getId());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    asignar(cancion, resultado.getDouble("promedio"), resultado.getInt("cantidad"));
                }
            }
        }
    }

    public void cargarTodas(List<Cancion> canciones) throws SQLException { // trae el promedio de todas las canciones en un sola consulta
        String sql = "SELECT cancion_id, AVG(nota) AS promedio, COUNT(*) AS cantidad "
                + "FROM calificaciones GROUP BY cancion_id";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                int id = resultado.getInt("cancion_id");
                for (Cancion cancion : canciones) {
                    if (cancion.getId() == id) {
                        asignar(cancion, resultado.getDouble("promedio"), resultado.getInt("cantidad"));
                    }
                }
            }
        }
    }

    private void asignar(Cancion cancion, double promedio, int cantidad) { // redondear a una decimal
        cancion.setCalificacion(Math.round(promedio * 10) / 10.0);
        cancion.setCantidadCalificaciones(cantidad);
    }
}