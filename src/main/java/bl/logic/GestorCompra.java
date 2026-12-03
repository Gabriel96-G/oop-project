package bl.logic;

import bl.entities.*;
import dl.daos.CompraDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class GestorCompra {
    private final CompraDAO compras;
    public GestorCompra(CompraDAO compras) { this.compras = compras; }

    public void cargarCompras(Usuario usuario) throws SQLException {
        usuario.cargarCompras(compras.listarCompradas(usuario.getId()));
    }

    public void comprarCancion(Usuario usuario, int cancionId) throws SQLException {
        validarUsuario(usuario);
        if (cancionId <= 0) throw new IllegalArgumentException("ID de cancion invalido");
        Cancion cancion = compras.buscarCancionPorId(cancionId);
        BigDecimal saldo = compras.comprar(usuario.getId(), cancionId);
        usuario.confirmarCompra(cancion, saldo);
    }

    public void recargarSaldo(Usuario usuario, BigDecimal monto) throws SQLException {
        validarUsuario(usuario);
        usuario.setSaldo(compras.recargarSaldo(usuario.getId(), monto));
    }

    public List<Cancion> listarCatalogo() throws SQLException { return compras.listarCatalogo(); }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() <= 0) throw new IllegalStateException("Debe iniciar sesion");
    }
}
