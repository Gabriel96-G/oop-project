package bl.logic;

import bl.entities.*;
import dl.daos.CuentaDAO;
import java.sql.SQLException;
import java.util.List;

public class GestorCuenta {
    private final CuentaDAO cuentas;

    public GestorCuenta(CuentaDAO cuentas) { this.cuentas = cuentas; }

    public List<Cuenta> listar() throws SQLException { return cuentas.listar(); }
    public boolean existeAdministrador() throws SQLException { return cuentas.existeAdministrador(); }

    public void registrarUsuario(Usuario usuario) throws SQLException {
        if (usuario == null || !usuario.esMayorDeEdad()) throw new IllegalArgumentException("Usuario invalido");
        cuentas.guardarUsuario(usuario);
    }

    public void registrarAdministrador(Administrador administrador) throws SQLException {
        if (administrador == null) throw new IllegalArgumentException("Administrador requerido");
        if (cuentas.existeAdministrador()) throw new IllegalStateException("Ya existe un administrador");
        cuentas.guardarAdministrador(administrador);
    }

    public Cuenta iniciarSesion(String nombre, String clave) throws SQLException {
        if (nombre == null || nombre.trim().isEmpty() || clave == null) {
            throw new IllegalArgumentException("Ingrese usuario y contrasena");
        }
        Cuenta cuenta = cuentas.buscarPorNombreUsuario(nombre.trim());
        if (cuenta == null || !cuenta.autenticar(nombre.trim(), clave)) {
            throw new IllegalStateException("Usuario o contrasena incorrectos");
        }
        return cuenta;
    }

    public void cambiarContrasenia(Cuenta cuenta, String actual, String nueva, String confirmacion) throws SQLException {
        if (cuenta == null || cuenta.getId() <= 0) throw new IllegalStateException("Debe iniciar sesion");
        Cuenta guardada = cuentas.buscarPorId(cuenta.getId());
        if (guardada == null) throw new IllegalStateException("La cuenta no existe");
        String nuevoHash = guardada.prepararCambioContrasenia(actual, nueva, confirmacion);
        cuentas.actualizarContrasenia(guardada.getId(), guardada.getContrasenia(), nuevoHash);
        cuenta.actualizarHash(nuevoHash);
    }
}
