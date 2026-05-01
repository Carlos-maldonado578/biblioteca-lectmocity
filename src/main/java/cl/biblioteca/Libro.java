package cl.biblioteca;

/**
 * Representa un libro del catálogo de la biblioteca LectMoCity.
 * Contiene atributos descriptivos y el estado de disponibilidad para préstamo.
 */
public class Libro {

    private int     id;
    private String  titulo;
    private String  autor;
    private int     yearPublicacion;
    private boolean disponible;

    /** Constructor para libros nuevos (sin ID asignado aún por la BD) */
    public Libro(String titulo, String autor, int yearPublicacion) {
        this.titulo          = titulo;
        this.autor           = autor;
        this.yearPublicacion = yearPublicacion;
        this.disponible      = true;
    }

    /** Constructor completo para libros recuperados desde la base de datos */
    public Libro(int id, String titulo, String autor,
                 int yearPublicacion, boolean disponible) {
        this.id              = id;
        this.titulo          = titulo;
        this.autor           = autor;
        this.yearPublicacion = yearPublicacion;
        this.disponible      = disponible;
    }

    public int     getId()              { return id; }
    public String  getTitulo()          { return titulo; }
    public String  getAutor()           { return autor; }
    public int     getYearPublicacion() { return yearPublicacion; }
    public boolean isDisponible()       { return disponible; }

    @Override
    public String toString() {
        return String.format("[ID:%d] \"%s\" - %s (%d) | %s",
            id, titulo, autor, yearPublicacion,
            disponible ? "DISPONIBLE" : "PRESTADO");
    }
}
