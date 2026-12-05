package dl.daos;

import bl.entities.Cancion;
import bl.entities.ListaReproduccion;
import dl.Connector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ListaReproduccionDAO {

    public void guardar(int usuarioId, ListaReproduccion lista) throws SQLException {
        if (lista.getId() != 0) {
            throw new IllegalStateException("La lista ya fue guardada");
        }
        String sql = "INSERT INTO listas_reproduccion (usuario_id, nombre, fecha_creacion) VALUES (?, ?, ?)";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, usuarioId);
            sentencia.setString(2, lista.getNombre());
            sentencia.setDate(3, Date.valueOf(lista.getFechaCreacion()));
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("MySQL no devolvió el ID de la lista");
                }
                lista.asignarId(claves.getInt(1));
            }
        }
    }

    public void agregarCancion(int listaId, int cancionId) throws SQLException {
        String sql = "INSERT INTO lista_canciones (lista_id, cancion_id) VALUES (?, ?)";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, listaId);
            sentencia.setInt(2, cancionId);
            sentencia.executeUpdate();
        }
    }

    public void quitarCancion(int listaId, int cancionId) throws SQLException {
        String sql = "DELETE FROM lista_canciones WHERE lista_id = ? AND cancion_id = ?";
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, listaId);
            sentencia.setInt(2, cancionId);
            sentencia.executeUpdate();
        }
    }

    // Nota: La segunda consulta trae pares (lista, canción) y cada canción se enlaza con el mismo objeto del catálogo (no una copia). Así las calificaciones y los Top 3 siguen consistentes.
    public List<ListaReproduccion> listarPorUsuario(int usuarioId, List<Cancion> catalogo) throws SQLException {
        List<ListaReproduccion> listas = new ArrayList<>();
        String sqlListas = "SELECT id, nombre, fecha_creacion FROM listas_reproduccion "
                + "WHERE usuario_id = ? ORDER BY id";
        String sqlCanciones = "SELECT lc.lista_id, lc.cancion_id FROM lista_canciones lc "
                + "JOIN listas_reproduccion l ON l.id = lc.lista_id "
                + "WHERE l.usuario_id = ? ORDER BY lc.lista_id";

        try (Connection conexion = Connector.getConnection()) {
            // 1. Las listas del usuario, todavía vacías
            try (PreparedStatement sentencia = conexion.prepareStatement(sqlListas)) {
                sentencia.setInt(1, usuarioId);
                try (ResultSet resultado = sentencia.executeQuery()) {
                    while (resultado.next()) {
                        ListaReproduccion lista = new ListaReproduccion(resultado.getString("nombre"),
                                resultado.getDate("fecha_creacion").toLocalDate(), new ArrayList<>());
                        lista.asignarId(resultado.getInt("id"));
                        listas.add(lista);
                    }
                }
            }
            // 2. Las canciones de esas listas, enlazadas con las canciones del catálogo
            try (PreparedStatement sentencia = conexion.prepareStatement(sqlCanciones)) {
                sentencia.setInt(1, usuarioId);
                try (ResultSet resultado = sentencia.executeQuery()) {
                    while (resultado.next()) {
                        int listaId = resultado.getInt("lista_id");
                        int cancionId = resultado.getInt("cancion_id");
                        for (ListaReproduccion lista : listas) {
                            if (lista.getId() == listaId) {
                                for (Cancion cancion : catalogo) {
                                    if (cancion.getId() == cancionId) {
                                        lista.agregarCancion(cancion);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return listas;
    }
}