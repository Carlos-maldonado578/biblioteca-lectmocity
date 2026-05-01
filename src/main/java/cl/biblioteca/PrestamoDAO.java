package cl.biblioteca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Objeto de Acceso a Datos para operaciones de préstamo y devolución.
 * Usa transacciones explícitas para garantizar la consistencia de los datos.
 */
public class PrestamoDAO {

    /**
     * Registra el préstamo de un libro a un usuario.
     * Verifica disponibilidad, inserta el préstamo y marca el libro como no disponible.
     */
    public void registrarPrestamo(int idLibro, String usuario) throws SQLException {
        Connection con = GestorConexion.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            // Verificar que el libro existe y está disponible
            String sqlCheck = "SELECT disponible FROM libros WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlCheck)) {
                ps.setInt(1, idLibro);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("No existe ningún libro con ID: " + idLibro);
                    }
                    if (!rs.getBoolean("disponible")) {
                        throw new SQLException("El libro con ID " + idLibro + " ya está prestado.");
                    }
                }
            }

            // Insertar registro de préstamo
            String sqlPrestamo = "INSERT INTO prestamos (id_libro, nombre_usuario) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlPrestamo)) {
                ps.setInt(1, idLibro);
                ps.setString(2, usuario);
                ps.executeUpdate();
            }

            // Marcar el libro como no disponible
            String sqlUpdate = "UPDATE libros SET disponible = FALSE WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idLibro);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Préstamo registrado: libro ID " + idLibro + " → " + usuario);

        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }

    /**
     * Registra la devolución de un libro prestado.
     * Actualiza la fecha de devolución y marca el libro como disponible.
     */
    public void registrarDevolucion(int idLibro, String usuario) throws SQLException {
        Connection con = GestorConexion.getConexion();
        boolean autoCommitOriginal = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            // Registrar fecha de devolución en el préstamo activo
            String sqlDevolucion = """
                UPDATE prestamos
                SET fecha_devolucion = CURRENT_TIMESTAMP
                WHERE id_libro = ? AND nombre_usuario = ? AND fecha_devolucion IS NULL
                """;
            try (PreparedStatement ps = con.prepareStatement(sqlDevolucion)) {
                ps.setInt(1, idLibro);
                ps.setString(2, usuario);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new SQLException(
                        "No se encontró un préstamo activo del libro ID " + idLibro + " para " + usuario);
                }
            }

            // Marcar el libro como disponible
            String sqlUpdate = "UPDATE libros SET disponible = TRUE WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idLibro);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Devolución registrada: libro ID " + idLibro + " devuelto por " + usuario);

        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(autoCommitOriginal);
        }
    }
}
