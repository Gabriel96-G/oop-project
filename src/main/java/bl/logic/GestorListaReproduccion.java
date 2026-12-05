package bl.logic;

import bl.entities.Cancion;
import bl.entities.ListaReproduccion;
import bl.entities.Usuario;
import dl.daos.ListaReproduccionDAO;
import java.sql.SQLException;
import java.util.List;

public class GestorListaReproduccion {
    private final ListaReproduccionDAO listas;

    public GestorListaReproduccion(ListaReproduccionDAO listas) {
        this.listas = listas;
    }

    public void cargarListas(Usuario usuario, List<Cancion> catalogo) throws SQLException {
        usuario.cargarListas(listas.listarPorUsuario(usuario.getId(), catalogo));
    }

    public ListaReproduccion crearLista(Usuario usuario, String nombre) throws SQLException {
        validarUsuario(usuario);
        ListaReproduccion lista = new ListaReproduccion(nombre); // valida el nombre
        for (ListaReproduccion existente : usuario.getListasReproduccion()) {
            if (existente.getNombre().equalsIgnoreCase(lista.getNombre())) {
                throw new IllegalStateException("Ya tiene una lista con ese nombre");
            }
        }
        listas.guardar(usuario.getId(), lista); // MySQL genera el ID
        usuario.agregarListaGuardada(lista);
        return lista;
    }

    public void agregarCancion(Usuario usuario, ListaReproduccion lista, Cancion cancion) throws SQLException {
        validarUsuario(usuario);
        usuario.agregarCancionALista(lista, cancion); // valida y actualiza la memoria
        try {
            listas.agregarCancion(lista.getId(), cancion.getId());
        } catch (SQLException e) {
            lista.quitarCancion(cancion); // si MySQL falla, se deshace el cambio en memoria
            throw e;
        }
    }

    public void quitarCancion(Usuario usuario, ListaReproduccion lista, Cancion cancion) throws SQLException {
        validarUsuario(usuario);
        usuario.quitarCancionDeLista(lista, cancion); // valida y actualiza la memoria
        try {
            listas.quitarCancion(lista.getId(), cancion.getId());
        } catch (SQLException e) {
            lista.agregarCancion(cancion); // si MySQL falla, se deshace el cambio en memoria
            throw e;
        }
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() <= 0) {
            throw new IllegalStateException("Debe iniciar sesión");
        }
    }
}