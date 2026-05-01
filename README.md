# Biblioteca LectMoCity

Sistema de gestión de biblioteca por consola. Permite agregar libros, realizar préstamos y devoluciones usando una base de datos H2 en memoria.

## Requisitos

- Java 17+
- Maven 3.6+

## Ejecutar el proyecto

```bash
mvn exec:java
```

Al iniciar, el sistema carga 3 libros de ejemplo y muestra el menú principal.

## Opciones del menú

| Opción | Acción |
|--------|--------|
| 1 | Agregar nuevo libro |
| 2 | Ver catálogo completo |
| 3 | Buscar libro por título |
| 4 | Realizar préstamo |
| 5 | Registrar devolución |
| 6 | Verificar disponibilidad |
| 0 | Salir |

## Revisar la base de datos en tiempo real (H2 Console)

Al iniciar la app, se levanta automáticamente una consola web para inspeccionar la base de datos.

1. Ejecuta el proyecto con `mvn exec:java`
2. Abre el navegador en: **http://localhost:8082**
3. Conéctate con los siguientes datos:

| Campo | Valor |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:biblioteca;DB_CLOSE_DELAY=-1` |
| Usuario | `sa` |
| Contraseña | *(dejar vacío)* |

4. Haz clic en **Connect**

Desde la consola puedes ejecutar SQL directamente, por ejemplo:

```sql
SELECT * FROM libros;
SELECT * FROM prestamos;
```

> La base de datos es en memoria: los datos se pierden al cerrar la aplicación.
