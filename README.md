#  Sistema de Biblioteca — Docker

## Estructura del proyecto de Sistema de Biblioteca

```
biblioteca/
├── Dockerfile
├── src/
│   ├── modelo/
│   │   ├── Libro.java
│   │   ├── Cliente.java
│   │   └── Prestamo.java
│   └── servicio/
│       ├── Persistencia.java
│       ├── BibliotecaService.java
│       ├── ControladorCliente.java
│       ├── ControladorPrestamo.java
│       └── main/
│           └── Main.java
└── data/           ←----------------- guarda los JSON 
```

---

### 1. Construir la imagen Docker:

docker build -t biblioteca-app .


### 2. Ejecutar el contenedor con persistencia de datos:

docker run -it --rm \
  -v biblioteca-data:/app/data \
  biblioteca-app


- `-v biblioteca-data:/app/data` → volumen con nombre para que los datos NO se pierdan

### 3. Detener y volver a ejecutar 

# Volver a ejecutar — los libros, clientes y préstamos 
docker run -it --rm \
  -v biblioteca-data:/app/data \
  biblioteca-app



### 5. Eliminar los datos 

docker volume rm biblioteca-data


---

##  Menú del sistema

| Opción | Funcionalidad |
|--------|--------------|
| 1 | Registrar libro |
| 2 | Listar libros |
| 3 | Registrar cliente |
| 4 | Listar clientes |
| 5 | Prestar libro |
| 6 | Devolver libro |
| 7 | Buscar libros |
| 8 | Historial de préstamos de un cliente |
| 9 | Libros más prestados |
| 10 | **Consultar multas de un cliente** |
| 11 | **Reservar libro**  |
| 12 | **Consultar reservas de un libro** |
| 13 | **Reporte general del sistema**  |
| 0 | Salir |

---

##  Persistencia de datos

Los datos se guardan automáticamente en archivos JSON dentro del volumen `biblioteca-data`:

- `libros.json` — libros registrados, estado, reservas
- `clientes.json` — clientes, multas pendientes
- `prestamos.json` — préstamos activos e histórico

---

## Sistema de multas

- Cada préstamo tiene **7 días de plazo** para devolver.
- Si se devuelve tarde: multa de **$500 por día de retraso**.
- La multa queda acumulada en el perfil del cliente (opción 10).

## Sistema de reservas

- Si un libro está prestado, otro cliente puede reservarlo (opción 11).
- Las reservas se atienden en orden de llegada.
- Al devolver un libro, el sistema indica automáticamente quién es el siguiente en la lista.
