package dl;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class Connector {
    private Connector() { }

    public static Connection getConnection() throws SQLException {
        Properties propiedades = new Properties();
        String archivo = System.getProperty("oop.db.config", "DB.properties");
        try (Reader entrada = Files.newBufferedReader(Path.of(archivo), StandardCharsets.UTF_8)) {
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer la configuracion DB.properties", e);
        }
        return DBAccess.abrirConexion(propiedades);
    }
}
