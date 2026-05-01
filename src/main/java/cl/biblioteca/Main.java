package cl.biblioteca;

/**
 * Punto de entrada del sistema de gestión de biblioteca LectMoCity Libros.
 * Inicializa el menú y garantiza el cierre de la conexión al finalizar.
 */
public class Main {

    public static void main(String[] args) {
        MenuBiblioteca menu = new MenuBiblioteca();
        try {
            menu.iniciar();
        } finally {
            // Garantizar cierre de conexión incluso si ocurre una excepción
            GestorConexion.cerrarConexion();
        }
    }
}
