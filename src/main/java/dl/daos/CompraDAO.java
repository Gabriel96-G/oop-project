package dl.daos;

import bl.entities.Cancion;
import dl.Connector;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {
    public boolean existeCompra(int usuarioId, int cancionId) throws SQLException {
        try (Connection conexion = Connector.getConnection()) {
            return existeCompra(conexion, usuarioId, cancionId);
        }
    }

    private boolean existeCompra(Connection conexion, int usuarioId, int cancionId) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT 1 FROM compras WHERE usuario_id = ? AND cancion_id = ?")) {
            sentencia.setInt(1, usuarioId);
            sentencia.setInt(2, cancionId);
            try (ResultSet resultado = sentencia.executeQuery()) { return resultado.next(); }
        }
    }

    public BigDecimal comprar(int usuarioId, int cancionId) throws SQLException {
        try (Connection conexion = Connector.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                BigDecimal saldo = bloquearSaldo(conexion, usuarioId);
                if (existeCompra(conexion, usuarioId, cancionId)) {
                    throw new IllegalStateException("La cancion ya fue comprada");
                }
                BigDecimal precio;
                try (PreparedStatement sentencia = conexion.prepareStatement(
                        "SELECT precio FROM canciones WHERE id = ? FOR UPDATE")) {
                    sentencia.setInt(1, cancionId);
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (!resultado.next()) throw new IllegalArgumentException("La cancion no existe");
                        precio = resultado.getBigDecimal(1);
                    }
                }
                if (precio == null || precio.signum() < 0) throw new IllegalStateException("Precio invalido");
                if (saldo.compareTo(precio) < 0) throw new IllegalStateException("Saldo insuficiente");
                BigDecimal nuevoSaldo = saldo.subtract(precio);
                actualizarSaldo(conexion, usuarioId, nuevoSaldo);
                try (PreparedStatement sentencia = conexion.prepareStatement(
                        "INSERT INTO compras (usuario_id, cancion_id, precio_pagado) VALUES (?, ?, ?)")) {
                    sentencia.setInt(1, usuarioId);
                    sentencia.setInt(2, cancionId);
                    sentencia.setBigDecimal(3, precio);
                    sentencia.executeUpdate();
                }
                conexion.commit();
                return nuevoSaldo;
            } catch (SQLException | RuntimeException e) {
                try { conexion.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        }
    }

    public BigDecimal recargarSaldo(int usuarioId, BigDecimal monto) throws SQLException {
        if (monto == null || monto.signum() <= 0 || monto.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Indique un monto positivo de maximo dos decimales");
        }
        try (Connection conexion = Connector.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                BigDecimal saldo = bloquearSaldo(conexion, usuarioId).add(monto);
                if (saldo.compareTo(new BigDecimal("99999999.99")) > 0) {
                    throw new IllegalArgumentException("El saldo excede el limite permitido");
                }
                actualizarSaldo(conexion, usuarioId, saldo);
                conexion.commit();
                return saldo;
            } catch (SQLException | RuntimeException e) {
                try { conexion.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        }
    }

    private BigDecimal bloquearSaldo(Connection conexion, int id) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                "SELECT saldo FROM usuarios WHERE cuenta_id = ? FOR UPDATE")) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) throw new IllegalArgumentException("Usuario no registrado");
                return resultado.getBigDecimal(1);
            }
        }
    }

    private void actualizarSaldo(Connection conexion, int id, BigDecimal saldo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement("UPDATE usuarios SET saldo = ? WHERE cuenta_id = ?")) {
            sentencia.setBigDecimal(1, saldo);
            sentencia.setInt(2, id);
            if (sentencia.executeUpdate() != 1) throw new SQLException("No se pudo actualizar el saldo");
        }
    }

    public List<Cancion> listarCompradas(int usuarioId) throws SQLException {
        return consultarCanciones("SELECT c.* FROM canciones c JOIN compras p ON p.cancion_id = c.id "
                + "WHERE p.usuario_id = ? ORDER BY c.id", usuarioId);
    }

    public List<Cancion> listarCatalogo() throws SQLException {
        return consultarCanciones("SELECT * FROM canciones ORDER BY id", null);
    }

    public Cancion buscarCancionPorId(int id) throws SQLException {
        List<Cancion> resultado = consultarCanciones("SELECT * FROM canciones WHERE id = ?", id);
        if (resultado.isEmpty()) throw new IllegalArgumentException("La cancion no existe");
        return resultado.get(0);
    }

    private List<Cancion> consultarCanciones(String sql, Integer usuarioId) throws SQLException {
        List<Cancion> canciones = new ArrayList<>();
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            if (usuarioId != null) sentencia.setInt(1, usuarioId);
            try (ResultSet r = sentencia.executeQuery()) {
                while (r.next()) {
                    Cancion cancion = new Cancion(r.getString("nombre"), r.getString("genero"),
                            r.getString("artista"), r.getString("compositor"),
                            r.getDate("fecha_lanzamiento").toLocalDate(), r.getString("album"),
                            r.getString("caratula"), r.getBigDecimal("precio"));
                    cancion.asignarId(r.getInt("id"));
                    canciones.add(cancion);
                }
            }
        }
        return canciones;
    }
}
