package cl.biblioteca;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de Acceso a Datos para la entidad Libro.
 * Implementa operaciones CRUD sobre la tabla 'libros'.
 */
public class LibroDAO {

    /**
     * Inserta un nuevo libro en la base de datos.
     */
    public void agregarLibro(Libro libro) throws SQLException {
        String sql = "INSERT INTO libros (titulo, autor, year_publicacion, disponible) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = GestorConexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setInt(3, libro.getYearPublicacion());
            ps.setBoolean(4, libro.isDisponible());
            ps.executeUpdate();
            System.out.println("Libro agregado: \"" + libro.getTitulo() + "\"");
        }
    }

    /**
     * Devuelve todos los libros del catálogo.
     */
    public List<Libro> obtenerTodosLosLibros() throws SQLException {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT id, titulo, autor, year_publicacion, disponible FROM libros ORDER BY id";
        try (PreparedStatement ps = GestorConexion.getConexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                libros.add(mapearLibro(rs));
            }
        }
        return libros;
    }

    /**
     * Busca libros cuyo título contenga el texto indicado (búsqueda parcial).
     */
    public List<Libro> buscarPorTitulo(String texto) throws SQLException {
        List<Libro> resultados = new ArrayList<>();
        String sql = "SELECT id, titulo, autor, year_publicacion, disponible FROM libros WHERE LOWER(titulo) LIKE LOWER(?)";
        try (PreparedStatement ps = GestorConexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearLibro(rs));
                }
            }
        }
        return resultados;
    }

    /**
     * Verifica si un libro está disponible para préstamo.
     */
    public boolean estaDisponible(int id) throws SQLException {
        String sql = "SELECT disponible FROM libros WHERE id = ?";
        try (PreparedStatement ps = GestorConexion.getConexion().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("disponible");
                }
            }
        }
        throw new SQLException("No existe ningún libro con ID: " + id);
    }

    private Libro mapearLibro(ResultSet rs) throws SQLException {
        return new Libro(
            rs.getInt("id"),
            rs.getString("titulo"),
            rs.getString("autor"),
            rs.getInt("year_publicacion"),
            rs.getBoolean("disponible")
        );
    }
}
