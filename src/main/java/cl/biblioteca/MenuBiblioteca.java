package cl.biblioteca;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Menú interactivo por consola para el sistema de biblioteca LectMoCity.
 * Coordina las operaciones entre LibroDAO, PrestamoDAO y el usuario.
 */
public class MenuBiblioteca {

    private final LibroDAO    libroDAO    = new LibroDAO();
    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final Scanner     scanner     = new Scanner(System.in);

    /** Inicia el ciclo principal del menú */
    public void iniciar() {
        System.out.println("=== Bienvenido a LectMoCity Libros ===");
        cargarDatosDemostracion();

        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            int opcion = leerEntero("Seleccione una opción: ");
            continuar = procesarOpcion(opcion);
        }
        System.out.println("¡Hasta pronto!");
    }

    private void mostrarMenu() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Agregar nuevo libro");
        System.out.println("2. Ver catálogo completo");
        System.out.println("3. Buscar libro por título");
        System.out.println("4. Realizar préstamo");
        System.out.println("5. Registrar devolución");
        System.out.println("6. Verificar disponibilidad");
        System.out.println("0. Salir");
    }

    private boolean procesarOpcion(int opcion) {
        try {
            switch (opcion) {
                case 1 -> agregarLibro();
                case 2 -> mostrarCatalogo();
                case 3 -> buscarLibro();
                case 4 -> realizarPrestamo();
                case 5 -> registrarDevolucion();
                case 6 -> verificarDisponibilidad();
                case 0 -> { return false; }
                default -> System.out.println("Opción no válida.");
            }
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
        }
        return true;
    }

    private void agregarLibro() throws SQLException {
        System.out.print("Título: ");
        String titulo = scanner.nextLine();
        System.out.print("Autor: ");
        String autor = scanner.nextLine();
        int year = leerEntero("Año de publicación: ");
        libroDAO.agregarLibro(new Libro(titulo, autor, year));
    }

    private void mostrarCatalogo() throws SQLException {
        List<Libro> libros = libroDAO.obtenerTodosLosLibros();
        if (libros.isEmpty()) {
            System.out.println("El catálogo está vacío.");
            return;
        }
        System.out.println("\n--- CATÁLOGO DE LA BIBLIOTECA ---");
        libros.forEach(System.out::println);
    }

    private void buscarLibro() throws SQLException {
        System.out.print("Ingrese fragmento del título: ");
        String texto = scanner.nextLine();
        List<Libro> resultados = libroDAO.buscarPorTitulo(texto);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron libros con ese título.");
        } else {
            resultados.forEach(System.out::println);
        }
    }

    private void realizarPrestamo() throws SQLException {
        mostrarCatalogo();
        int id = leerEntero("ID del libro a prestar: ");
        System.out.print("Nombre del usuario: ");
        String usuario = scanner.nextLine();
        prestamoDAO.registrarPrestamo(id, usuario);
    }

    private void registrarDevolucion() throws SQLException {
        int id = leerEntero("ID del libro a devolver: ");
        System.out.print("Nombre del usuario: ");
        String usuario = scanner.nextLine();
        prestamoDAO.registrarDevolucion(id, usuario);
    }

    private void verificarDisponibilidad() throws SQLException {
        int id = leerEntero("ID del libro: ");
        boolean disponible = libroDAO.estaDisponible(id);
        System.out.println("Estado: " + (disponible ? "DISPONIBLE" : "PRESTADO"));
    }

    private int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextInt()) {
            System.out.print("Ingrese un número válido: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine(); // limpiar buffer
        return valor;
    }

    /** Carga libros de ejemplo para demostración del sistema */
    private void cargarDatosDemostracion() {
        try {
            libroDAO.agregarLibro(new Libro("Cien años de soledad",
                "Gabriel García Márquez", 1967));
            libroDAO.agregarLibro(new Libro("Don Quijote de la Mancha",
                "Miguel de Cervantes", 1605));
            libroDAO.agregarLibro(new Libro("La vorágine",
                "José Eustasio Rivera", 1924));
            System.out.println("Catálogo inicial cargado con 3 libros de ejemplo.");
        } catch (SQLException e) {
            System.err.println("Error al cargar datos iniciales: " + e.getMessage());
        }
    }
}
