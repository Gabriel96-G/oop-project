package bl.logic;

import bl.entities.Cancion;
import bl.entities.Usuario;
import dl.daos.CalificacionDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

public class GestorCalificacion {
    private final CalificacionDAO calificaciones;

    public GestorCalificacion(CalificacionDAO calificaciones) {
        this.calificaciones = calificaciones;
    }

    public void calificarCancion(Usuario usuario, Cancion cancion, double nota) throws SQLException {
        if (usuario == null || cancion == null) {
            throw new IllegalArgumentException("Usuario y canción son requeridos");
        }
        if (!usuario.tieneCancion(cancion)) {
            throw new IllegalStateException("Primero debe comprar la canción");
        }
        if (Double.isNaN(nota) || nota < 0.0 || nota > 5.0) {
            throw new IllegalArgumentException("La calificación debe estar entre 0.0 y 5.0");
        }
        BigDecimal notaRedondeada = BigDecimal.valueOf(nota).setScale(1, RoundingMode.HALF_UP);
        calificaciones.guardar(usuario.getId(), cancion.getId(), notaRedondeada);
        calificaciones.cargarCalificacion(cancion);
    }

    public void cargarCalificaciones(List<Cancion> canciones) throws SQLException {
        calificaciones.cargarTodas(canciones);
    }
}