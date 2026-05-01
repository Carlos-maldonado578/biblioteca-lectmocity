package cl.biblioteca;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.h2.tools.Server;

/**
 * Singleton que gestiona la conexión JDBC a la base de datos H2 en memoria.
 * Crea las tablas necesarias al iniciar si no existen.
 */
public class GestorConexion {

    private static final String URL      = "jdbc:h2:mem:biblioteca;DB_CLOSE_DELAY=-1";
    private static final String USUARIO  = "sa";
    private static final String PASSWORD = "";

    private static Connection conexion;
    private static Server     webServer;

    private GestorConexion() {}

    /**
     * Devuelve la conexión única a la base de datos, creándola si no existe.
     */
    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            crearTablas();
            webServer = Server.createWebServer("-webPort", "8082").start();
            System.out.println("H2 Console disponible en: http://localhost:8082");
            System.out.println("  JDBC URL: " + URL);
            System.out.println("  Usuario:  sa  |  Contraseña: (vacía)");
        }
        return conexion;
    }

    /** Cierra la conexión y detiene la consola web H2. Llamado desde Main al finalizar. */
    public static void cerrarConexion() {
        if (webServer != null) webServer.stop();
        if (conexion != null) {
            try {
                conexion.close();
                System.out.println("Conexión a la base de datos cerrada.");
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    private static void crearTablas() throws SQLException {
        try (Statement stmt = conexion.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS libros (
                    id               INTEGER PRIMARY KEY AUTO_INCREMENT,
                    titulo           VARCHAR(255) NOT NULL,
                    autor            VARCHAR(255) NOT NULL,
                    year_publicacion INTEGER,
                    disponible       BOOLEAN DEFAULT TRUE
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS prestamos (
                    id               INTEGER PRIMARY KEY AUTO_INCREMENT,
                    id_libro         INTEGER NOT NULL,
                    nombre_usuario   VARCHAR(255) NOT NULL,
                    fecha_prestamo   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    fecha_devolucion TIMESTAMP,
                    FOREIGN KEY (id_libro) REFERENCES libros(id)
                )
                """);
        }
    }
}
