package dl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBAccess {
    private DBAccess() { }

    public static Connection abrirConexion(Properties configuracion) throws SQLException {
        String url = configuracion.getProperty("db.url", "").trim();
        String usuario = configuracion.getProperty("db.usuario", "").trim();
        if (url.isEmpty() || usuario.isEmpty()) {
            throw new SQLException("Debe configurar db.url y db.usuario en DB.properties");
        }
        Properties acceso = new Properties();
        acceso.setProperty("user", usuario);
        acceso.setProperty("password", configuracion.getProperty("db.contrasenia", ""));
        acceso.setProperty("connectTimeout", "5000");
        acceso.setProperty("socketTimeout", "10000");
        return DriverManager.getConnection(url, acceso);
    }
}
