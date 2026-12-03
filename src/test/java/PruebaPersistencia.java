import bl.entities.*;
import bl.logic.*;
import dl.Connector;
import dl.daos.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.concurrent.*;

public class PruebaPersistencia {
    private static int verificaciones;
    private static void comprobar(boolean resultado) {
        if (!resultado) throw new AssertionError("Fallo en comprobacion " + (verificaciones + 1));
        verificaciones++;
    }
    private static void rechazar(Accion accion) throws Exception {
        try { accion.ejecutar(); }
        catch (IllegalArgumentException | IllegalStateException | SQLException esperado) {
            verificaciones++; return;
        }
        throw new AssertionError("La operacion debio ser rechazada");
    }
    private interface Accion { void ejecutar() throws Exception; }
    private static Usuario usuario(String nombre) {
        return new Usuario(nombre + "@ejemplo.com", nombre, "Clave123!", "Clave123!", nombre,
                LocalDate.of(2000, 1, 1), "Costarricense", "123", null);
    }
    private static void ejecutar(String sql) throws SQLException {
        try (Connection c = Connector.getConnection(); Statement s = c.createStatement()) { s.execute(sql); }
    }
    private static void script(String archivo) throws Exception {
        for (String sql : Files.readString(Path.of(archivo)).replaceAll("(?m)^--.*$", "").split(";")) {
            if (!sql.isBlank()) ejecutar(sql);
        }
    }
    public static void main(String[] args) throws Exception {
        if (!Boolean.getBoolean("oop.test.isolated")) {
            throw new IllegalStateException("Use solo una base aislada con -Doop.test.isolated=true");
        }
        script("docs/sql/database.sql");
        ejecutar("CREATE TABLE canciones (id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(150) NOT NULL, "
                + "genero VARCHAR(60), artista VARCHAR(150), compositor VARCHAR(150), fecha_lanzamiento DATE, "
                + "album VARCHAR(150), caratula VARCHAR(255), precio DECIMAL(10,2) NOT NULL) ENGINE=InnoDB");
        script("docs/sql/compras.sql");
        ejecutar("INSERT INTO canciones(nombre,genero,artista,compositor,fecha_lanzamiento,precio) VALUES "
                + "('A','Rock','Banda','Autor','2020-01-01',1.99),('B','Rock','Banda','Autor','2020-01-01',4.00),"
                + "('C','Rock','Banda','Autor','2020-01-01',4.00)");
        CuentaDAO cuentas = new CuentaDAO();
        CompraDAO compras = new CompraDAO();
        GestorCuenta gestor = new GestorCuenta(cuentas);
        GestorCompra gestorCompra = new GestorCompra(compras);
        Usuario u = usuario("sebas");
        gestor.registrarUsuario(u);
        comprobar(u.getId() > 0);
        comprobar(u.getSaldo().compareTo(new BigDecimal("4.99")) == 0);
        comprobar(!u.getContrasenia().equals("Clave123!"));
        comprobar(gestor.iniciarSesion("SEBAS", "Clave123!").getId() == u.getId());
        rechazar(() -> gestor.iniciarSesion("sebas", "incorrecta"));
        rechazar(() -> gestor.registrarUsuario(usuario("sebas")));
        Usuario largo = usuario("x".repeat(60));
        rechazar(() -> gestor.registrarUsuario(largo));
        comprobar(largo.getId() == 0);
        Usuario parcial = usuario("parcial");
        parcial.setNombreCompleto("a".repeat(200));
        rechazar(() -> gestor.registrarUsuario(parcial));
        comprobar(cuentas.buscarPorNombreUsuario("parcial") == null);
        Administrador admin = new Administrador("admin@ejemplo.com", "admin", "Admin123!", "Admin123!");
        gestor.registrarAdministrador(admin);
        comprobar(gestor.existeAdministrador());
        rechazar(() -> cuentas.guardarAdministrador(new Administrador("otro@ejemplo.com", "otro", "Admin123!", "Admin123!")));
        rechazar(() -> gestor.cambiarContrasenia(u, "mala", "Nueva123!", "Nueva123!"));
        comprobar(u.autenticar("sebas", "Clave123!"));
        gestor.cambiarContrasenia(u, "Clave123!", "Nueva123!", "Nueva123!");
        comprobar(gestor.iniciarSesion("sebas", "Nueva123!") != null);
        rechazar(() -> gestor.iniciarSesion("sebas", "Clave123!"));
        gestorCompra.comprarCancion(u, 1);
        comprobar(u.getSaldo().compareTo(new BigDecimal("3.00")) == 0);
        comprobar(u.tieneCancion(compras.buscarCancionPorId(1)));
        rechazar(() -> gestorCompra.comprarCancion(u, 1));
        rechazar(() -> gestorCompra.comprarCancion(u, 2));
        rechazar(() -> gestorCompra.recargarSaldo(u, new BigDecimal("0.001")));
        comprobar(((Usuario)cuentas.buscarPorId(u.getId())).getSaldo().compareTo(new BigDecimal("3.00")) == 0);
        gestorCompra.recargarSaldo(u, new BigDecimal("5.00"));
        Usuario recuperado = (Usuario) new GestorCuenta(new CuentaDAO()).iniciarSesion("sebas", "Nueva123!");
        new GestorCompra(new CompraDAO()).cargarCompras(recuperado);
        comprobar(recuperado.getSaldo().compareTo(new BigDecimal("8.00")) == 0);
        comprobar(recuperado.getCancionesCompradas().size() == 1);
        ejecutar("CREATE TRIGGER fallo_compra BEFORE INSERT ON compras FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='fallo de prueba'");
        rechazar(() -> gestorCompra.comprarCancion(u, 2));
        comprobar(((Usuario)cuentas.buscarPorId(u.getId())).getSaldo().compareTo(new BigDecimal("8.00")) == 0);
        comprobar(!compras.existeCompra(u.getId(),2));
        comprobar(u.getSaldo().compareTo(new BigDecimal("8.00")) == 0);
        ejecutar("DROP TRIGGER fallo_compra");
        Usuario concurrente = usuario("concurrente"); gestor.registrarUsuario(concurrente);
        ExecutorService ejecutor = Executors.newFixedThreadPool(2);
        CountDownLatch salida = new CountDownLatch(1);
        try {
            Callable<Boolean> compraB = () -> {salida.await(); try {new CompraDAO().comprar(concurrente.getId(),2);return true;} catch(IllegalStateException e){return false;}};
            Callable<Boolean> compraC = () -> {salida.await(); try {new CompraDAO().comprar(concurrente.getId(),3);return true;} catch(IllegalStateException e){return false;}};
            Future<Boolean> b=ejecutor.submit(compraB), c=ejecutor.submit(compraC); salida.countDown();
            comprobar(b.get(20, TimeUnit.SECONDS) != c.get(20, TimeUnit.SECONDS));
            comprobar(((Usuario)cuentas.buscarPorId(concurrente.getId())).getSaldo().compareTo(new BigDecimal("0.99")) == 0);
            comprobar(compras.listarCompradas(concurrente.getId()).size() == 1);
        } finally { ejecutor.shutdownNow(); }
        System.out.println("OK: " + verificaciones + " comprobaciones contra MySQL aislado");
    }
}
