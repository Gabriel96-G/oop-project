package dl.daos;

import bl.entities.*;
import dl.Connector;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO {
    private static final String SELECT = "SELECT c.*, u.nombre_completo, u.fecha_nacimiento, "
            + "u.nacionalidad, u.cedula, u.avatar, u.saldo FROM cuentas c "
            + "LEFT JOIN usuarios u ON u.cuenta_id = c.id";

    public Cuenta buscarPorId(int id) throws SQLException {
        return buscar("c.id = ?", id);
    }

    public Cuenta buscarPorNombreUsuario(String nombre) throws SQLException {
        return buscar("c.nombre_usuario = ?", nombre);
    }

    private Cuenta buscar(String condicion, Object valor) throws SQLException {
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SELECT + " WHERE " + condicion)) {
            sentencia.setObject(1, valor);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? reconstruir(resultado) : null;
            }
        }
    }

    public List<Cuenta> listar() throws SQLException {
        List<Cuenta> cuentas = new ArrayList<>();
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SELECT + " ORDER BY c.id");
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) cuentas.add(reconstruir(resultado));
        }
        return cuentas;
    }

    public boolean existeAdministrador() throws SQLException {
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     "SELECT id FROM cuentas WHERE rol = 'ADMINISTRADOR'");
             ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next();
        }
    }

    public void guardarUsuario(Usuario usuario) throws SQLException {
        if (usuario.getId() != 0) throw new IllegalStateException("El usuario ya fue guardado");
        int id;
        try (Connection conexion = Connector.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                id = insertarCuenta(conexion, usuario);
                String sql = "INSERT INTO usuarios (cuenta_id, nombre_completo, fecha_nacimiento, "
                        + "nacionalidad, cedula, avatar, saldo) VALUES (?, ?, ?, ?, ?, ?, 4.99)";
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    sentencia.setInt(1, id);
                    sentencia.setString(2, usuario.getNombreCompleto());
                    sentencia.setDate(3, Date.valueOf(usuario.getFechaNacimiento()));
                    sentencia.setString(4, usuario.getNacionalidad());
                    sentencia.setString(5, usuario.getCedula());
                    sentencia.setString(6, usuario.getAvatar());
                    sentencia.executeUpdate();
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                try { conexion.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        }
        usuario.asignarId(id);
        usuario.setSaldo(new java.math.BigDecimal("4.99"));
    }

    public void guardarAdministrador(Administrador administrador) throws SQLException {
        if (administrador.getId() != 0) throw new IllegalStateException("El administrador ya fue guardado");
        int id;
        try (Connection conexion = Connector.getConnection()) {
            id = insertarCuenta(conexion, administrador);
        }
        administrador.asignarId(id);
    }

    private int insertarCuenta(Connection conexion, Cuenta cuenta) throws SQLException {
        String sql = "INSERT INTO cuentas (correo, nombre_usuario, contrasenia_hash, rol) VALUES (?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cuenta.getCorreoElectronico());
            sentencia.setString(2, cuenta.getNombreUsuario());
            sentencia.setString(3, cuenta.getContrasenia());
            sentencia.setString(4, cuenta.getRol());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("MySQL no devolvio el ID de cuenta");
                return claves.getInt(1);
            }
        }
    }

    public void actualizarContrasenia(int id, String hashAnterior, String hashNuevo) throws SQLException {
        try (Connection conexion = Connector.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(
                     "UPDATE cuentas SET contrasenia_hash = ? WHERE id = ? AND contrasenia_hash = ?")) {
            sentencia.setString(1, hashNuevo);
            sentencia.setInt(2, id);
            sentencia.setString(3, hashAnterior);
            if (sentencia.executeUpdate() != 1) {
                throw new IllegalStateException("La cuenta cambio. Inicie sesion nuevamente");
            }
        }
    }

    private Cuenta reconstruir(ResultSet r) throws SQLException {
        if (r.getString("rol").equals("ADMINISTRADOR")) {
            return Administrador.desdePersistencia(r.getInt("id"), r.getString("correo"),
                    r.getString("nombre_usuario"), r.getString("contrasenia_hash"));
        }
        if (r.getDate("fecha_nacimiento") == null) throw new SQLException("Usuario sin datos personales");
        return Usuario.desdePersistencia(r.getInt("id"), r.getString("correo"),
                r.getString("nombre_usuario"), r.getString("contrasenia_hash"),
                r.getString("nombre_completo"), r.getDate("fecha_nacimiento").toLocalDate(),
                r.getString("nacionalidad"), r.getString("cedula"), r.getString("avatar"), r.getBigDecimal("saldo"));
    }
}
