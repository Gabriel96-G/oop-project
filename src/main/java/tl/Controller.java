package tl;

import bl.entities.*;
import bl.logic.*;
import bl.exceptions.PersistenciaException;
import dl.daos.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class Controller {
    private final Aplicacion aplicacion;
    private final GestorCuenta cuentas;
    private final GestorCompra compras;
    private final GestorCancion gestorCanciones;
    private final GestorCalificacion calificaciones;
    private final GestorListaReproduccion gestorListas;
    private ReproductorConsola reproductor = new ReproductorConsola();

    public Controller(Aplicacion aplicacion) {
        this.aplicacion = aplicacion;
        this.cuentas = new GestorCuenta(new CuentaDAO());
        this.compras = new GestorCompra(new CompraDAO());
        this.gestorCanciones = new GestorCancion(new CancionDAO());
        this.calificaciones = new GestorCalificacion(new CalificacionDAO());
        this.gestorListas = new GestorListaReproduccion(new ListaReproduccionDAO());
    }

    public Aplicacion getAplicacion() { return aplicacion; }

    public java.util.List<Cancion> obtenerCatalogo() {
        return aplicacion.getCanciones();
    }

    public java.util.List<Usuario> obtenerUsuarios() {
        return aplicacion.getUsuarios();
    }

    public java.util.List<Administrador> obtenerAdministradores() {
        return aplicacion.getAdministradores();
    }

    public Cancion buscarCancionPorId(int id) {
        return aplicacion.buscarCancionPorId(id);
    }

    public java.util.List<Cancion> buscarCancionesPorNombre(String texto) {
        return aplicacion.buscarCancionesPorNombre(texto);
    }

    public java.util.List<Cancion> buscarCancionesPorGenero(String texto) {
        return aplicacion.buscarCancionesPorGenero(texto);
    }

    public java.util.List<Cancion> buscarCancionesPorArtista(String texto) {
        return aplicacion.buscarCancionesPorArtista(texto);
    }

    public java.util.List<Cancion> top3MejorCalificadas() {
        return aplicacion.top3MejorCalificadas();
    }

    public java.util.List<Cancion> top3MasCompradas() {
        return aplicacion.top3MasCompradas();
    }

    public java.util.List<Cancion> top3MasIncluidasEnListas() {
        return aplicacion.top3MasIncluidasEnListas();
    }

    public java.util.List<ListaReproduccion> buscarListasPorNombre(Usuario usuario, String texto) {
        return usuario.buscarListasPorNombre(texto);
    }

    public void reiniciarReproductor() {
        reproductor = new ReproductorConsola();
    }

    public String reproducirMuestra(Cancion cancion) {
        return reproductor.reproducirMuestra(cancion);
    }

    public void agregarACola(Usuario usuario, Cancion cancion) {
        reproductor.agregarACola(usuario, cancion);
    }

    public String mostrarCola() {
        return reproductor.mostrarCola();
    }

    public int cantidadPendientes() {
        return reproductor.cantidadPendientes();
    }

    public String reproducirSiguiente() {
        return reproductor.reproducirSiguiente();
    }

    public String detenerReproduccion() {
        return reproductor.detener();
    }

    public void cargarCuentas() {
        try {
            aplicacion.getUsuarios().clear();
            aplicacion.getAdministradores().clear();
            for (Cuenta cuenta : cuentas.listar()) {
                if (cuenta instanceof Usuario) aplicacion.registrarUsuario((Usuario) cuenta);
                else aplicacion.registrarAdministrador((Administrador) cuenta);
            }
        } catch (SQLException e) { throw error(e); }
    }

    public void cargarCatalogo() {
        try {
            aplicacion.setCanciones(compras.listarCatalogo());
            calificaciones.cargarCalificaciones(aplicacion.getCanciones());
            for (Usuario usuario : aplicacion.getUsuarios()) {
                compras.cargarCompras(usuario);
                vincularCompras(usuario);
                gestorListas.cargarListas(usuario, aplicacion.getCanciones());
            }
        }
        catch (SQLException e) { throw error(e); }
    }

    public Cuenta iniciarSesion(String nombre, String clave) {
        try {
            Cuenta cuenta = cuentas.iniciarSesion(nombre, clave);
            if (cuenta instanceof Usuario) {
                Usuario recuperado = (Usuario) cuenta;
                compras.cargarCompras(recuperado);
                vincularCompras(recuperado);
                for (Usuario existente : aplicacion.getUsuarios()) {
                    if (existente.getId() == recuperado.getId()) {
                        existente.setSaldo(recuperado.getSaldo());
                        existente.actualizarHash(recuperado.getContrasenia());
                        existente.cargarCompras(recuperado.getCancionesCompradas());
                        return existente;
                    }
                }
                gestorListas.cargarListas(recuperado, aplicacion.getCanciones());
                aplicacion.registrarUsuario(recuperado);
            }
            return cuenta;
        } catch (SQLException e) { throw error(e); }
    }

    public void registrarUsuario(Usuario usuario) {
        try { cuentas.registrarUsuario(usuario); aplicacion.registrarUsuario(usuario); }
        catch (SQLException e) { throw error(e); }
    }

    public void registrarAdministrador(Administrador administrador) {
        try { cuentas.registrarAdministrador(administrador); aplicacion.registrarAdministrador(administrador); }
        catch (SQLException e) { throw error(e); }
    }


    public Cancion registrarCancion(Cuenta cuenta, String nombre, String genero,
                                    String artista, String compositor, LocalDate fechaLanzamiento,
                                    String album, String caratula, BigDecimal precio) {

        validarAdministrador(cuenta);

        try {
            Cancion cancion = gestorCanciones.registrarCancion(
                    nombre, genero, artista, compositor,
                    fechaLanzamiento, album, caratula, precio);

            aplicacion.registrarCancion(cancion);
            return cancion;

        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void calificarCancion(Usuario usuario, Cancion cancion, double nota) {
        try {
            calificaciones.calificarCancion(usuario, cancion, nota);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public ListaReproduccion crearListaReproduccion(Usuario usuario, String nombre) {
        try {
            return gestorListas.crearLista(usuario, nombre);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void agregarCancionALista(Usuario usuario, ListaReproduccion lista, Cancion cancion) {
        try {
            gestorListas.agregarCancion(usuario, lista, cancion);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public void quitarCancionDeLista(Usuario usuario, ListaReproduccion lista, Cancion cancion) {
        try {
            gestorListas.quitarCancion(usuario, lista, cancion);
        } catch (SQLException e) {
            throw error(e);
        }
    }

    public boolean existeAdministrador() {
        try { return cuentas.existeAdministrador(); }
        catch (SQLException e) { throw error(e); }
    }

    public void comprarCancion(Usuario usuario, int id) {
        try { compras.comprarCancion(usuario, id); vincularCompras(usuario); }
        catch (SQLException e) { throw error(e); }
    }

    public String recargarSaldo(Usuario usuario, BigDecimal monto) {
        try { compras.recargarSaldo(usuario, monto); return "Recarga guardada correctamente"; }
        catch (SQLException e) { throw error(e); }
    }

    public void cambiarContrasenia(Cuenta cuenta, String actual, String nueva, String confirmacion) {
        try { cuentas.cambiarContrasenia(cuenta, actual, nueva, confirmacion); }
        catch (SQLException e) { throw error(e); }
    }

    private void vincularCompras(Usuario usuario) {
        java.util.List<Cancion> vinculadas = new java.util.ArrayList<>();
        for (Cancion comprada : usuario.getCancionesCompradas()) {
            Cancion referencia = comprada;
            for (Cancion catalogada : aplicacion.getCanciones()) {
                if (catalogada.getId() == comprada.getId()) {
                    referencia = catalogada;
                    break;
                }
            }
            vinculadas.add(referencia);
        }
        usuario.cargarCompras(vinculadas);
    }

    private void validarAdministrador(Cuenta cuenta) {
        if (!(cuenta instanceof Administrador) || cuenta.getId() <= 0) {
            throw new IllegalStateException(
                    "Solo un administrador registrado puede subir canciones.");
        }
        for (Administrador administrador : aplicacion.getAdministradores()) {
            if (administrador.getId() == cuenta.getId()) {
                return;
            }
        }
        throw new IllegalStateException(
                "El administrador no existe en el sistema.");
    }

    private PersistenciaException error(SQLException e) {
        if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
            return new PersistenciaException("Registro duplicado o relacion invalida. Revise los datos", e);
        }
        return new PersistenciaException("No se pudo completar la operacion en MySQL. Revise la configuracion y las tablas", e);
    }
}
