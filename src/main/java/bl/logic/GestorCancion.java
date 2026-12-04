package bl.logic;

import bl.entities.Cancion;
import dl.daos.CancionDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class GestorCancion {
    private final CancionDAO canciones;

    public GestorCancion(CancionDAO canciones) {
        this.canciones = canciones;
    }

    public Cancion registrarCancion(String nombre, String genero, String artista,
                                    String compositor, LocalDate fechaLanzamiento,
                                    String album, String caratula, BigDecimal precio) throws SQLException {
        Cancion cancion = new Cancion(nombre, genero, artista, compositor,
                fechaLanzamiento, album, caratula, precio);
        canciones.guardar(cancion);
        return cancion;
    }
}