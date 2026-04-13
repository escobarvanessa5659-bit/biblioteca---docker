package main;

import modelo.Cliente;
import modelo.Libro;
import modelo.Prestamo;
import servicio.BibliotecaService;
import servicio.ControladorCliente;
import servicio.ControladorPrestamo;
import servicio.Persistencia;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Persistencia persistencia        = new Persistencia();
        BibliotecaService bibliotecaService = new BibliotecaService(persistencia);
        ControladorCliente controladorCliente = new ControladorCliente(persistencia);
        ControladorPrestamo controladorPrestamo = new ControladorPrestamo(
            persistencia, bibliotecaService, controladorCliente
        );

        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n===== SISTEMA BIBLIOTECA =====");
            System.out.println(" 1. Registrar libro");
            System.out.println(" 2. Listar libros");
            System.out.println(" 3. Registrar cliente");
            System.out.println(" 4. Listar clientes");
            System.out.println(" 5. Prestar libro");
            System.out.println(" 6. Devolver libro");
            System.out.println(" 7. Buscar libros");
            System.out.println(" 8. Historial de prestamos de un cliente");
            System.out.println(" 9. Libros mas prestados");
            System.out.println("10. Consultar multas de un cliente");
            System.out.println("11. Reservar libro");
            System.out.println("12. Consultar reservas de un libro");
            System.out.println("13. Reporte general del sistema");
            System.out.println(" 0. Salir");
            System.out.print("Seleccione opcion: ");

            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Opcion invalida.");
                opcion = -1;
                continue;
            }

            switch (opcion) {

                // ======= 1. REGISTRAR LIBRO =======
                case 1:
                    System.out.println("\n=== REGISTRAR LIBRO ===");
                    try {
                        System.out.print("ID: ");
                        int id = Integer.parseInt(sc.nextLine().trim());

                        System.out.print("Titulo: ");
                        String titulo = sc.nextLine();

                        System.out.print("Autor: ");
                        String autor = sc.nextLine();

                        System.out.print("Editorial: ");
                        String editorial = sc.nextLine();

                        System.out.print("Año Publicacion: ");
                        int anio = Integer.parseInt(sc.nextLine().trim());

                        System.out.print("Categoria: ");
                        String categoria = sc.nextLine();

                        Libro libro = new Libro(id, titulo, autor, editorial, anio, categoria, Libro.DISPONIBLE);

                        if (bibliotecaService.registrarLibro(libro)) {
                            System.out.println("✓ Libro registrado correctamente.");
                        } else {
                            System.out.println("✗ Error: ID ya existe.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: ingrese un numero valido.");
                    }
                    break;

                // ======= 2. LISTAR LIBROS =======
                case 2:
                    System.out.println("\n=== LISTA DE LIBROS ===");
                    ArrayList<Libro> todos = bibliotecaService.listarLibros();
                    if (todos.isEmpty()) {
                        System.out.println("No hay libros registrados.");
                    } else {
                        for (Libro l : todos) {
                            System.out.println("--------------------------------");
                            System.out.println(l.mostrarInformacion());
                        }
                    }
                    break;

                // ======= 3. REGISTRAR CLIENTE =======
                case 3:
                    System.out.println("\n=== REGISTRAR CLIENTE ===");
                    System.out.print("Nombre: ");
                    String nombre = sc.nextLine();

                    System.out.print("Documento: ");
                    String documento = sc.nextLine();

                    System.out.print("Telefono: ");
                    String telefono = sc.nextLine();

                    System.out.print("Direccion: ");
                    String direccion = sc.nextLine();

                    Cliente nuevoCliente = new Cliente(nombre, documento, telefono, direccion, false);
                    if (controladorCliente.registrar(nuevoCliente)) {
                        System.out.println("✓ Cliente registrado correctamente.");
                    } else {
                        System.out.println("✗ Cliente ya existe.");
                    }
                    break;

                // ======= 4. LISTAR CLIENTES =======
                case 4:
                    System.out.println("\n=== LISTA DE CLIENTES ===");
                    ArrayList<Cliente> clientes = controladorCliente.listarClientes();
                    if (clientes.isEmpty()) {
                        System.out.println("No hay clientes registrados.");
                    } else {
                        for (Cliente c : clientes) {
                            System.out.println("--------------------------------");
                            System.out.println("Nombre: "         + c.getNombre());
                            System.out.println("Documento: "      + c.getDocumento());
                            System.out.println("Telefono: "       + c.getTelefono());
                            System.out.println("Direccion: "      + c.getDireccion());
                            System.out.println("Libro prestado: " + c.isLibroPrestado());
                            System.out.printf( "Multa pendiente: $%.0f%n", c.getMultaPendiente());
                        }
                    }
                    break;

                // ======= 5. PRESTAR LIBRO =======
                case 5:
                    System.out.println("\n=== PRESTAR LIBRO ===");
                    try {
                        System.out.print("ID del libro: ");
                        int idLibro = Integer.parseInt(sc.nextLine().trim());

                        System.out.print("Documento del cliente: ");
                        String docCliente = sc.nextLine();

                        Libro libroPrestamo    = bibliotecaService.buscarLibroPorId(idLibro);
                        Cliente clientePrestamo = controladorCliente.buscar(docCliente);

                        if (libroPrestamo == null)  { System.out.println("Libro no encontrado.");   break; }
                        if (clientePrestamo == null) { System.out.println("Cliente no encontrado."); break; }

                        System.out.println(controladorPrestamo.registrarPrestamo(libroPrestamo, clientePrestamo));
                    } catch (NumberFormatException e) {
                        System.out.println("Error: ingrese un numero valido.");
                    }
                    break;

                // ======= 6. DEVOLVER LIBRO =======
                case 6:
                    System.out.println("\n=== DEVOLVER LIBRO ===");
                    try {
                        System.out.print("ID del libro: ");
                        int idDev = Integer.parseInt(sc.nextLine().trim());

                        Prestamo prestamo = null;
                        for (Prestamo p : controladorPrestamo.getListaPrestamos()) {
                            if (p.getLibro().getId() == idDev && p.isActivo()) {
                                prestamo = p;
                                break;
                            }
                        }

                        if (prestamo == null) {
                            System.out.println("No hay prestamo activo para este libro.");
                            break;
                        }

                        System.out.println(controladorPrestamo.registrarDevolucion(prestamo));
                    } catch (NumberFormatException e) {
                        System.out.println("Error: ingrese un numero valido.");
                    }
                    break;

                // ======= 7. BUSCAR LIBROS =======
                case 7:
                    System.out.println("\n=== BUSCAR LIBROS ===");
                    System.out.print("Ingrese titulo, autor o categoria: ");
                    String criterio = sc.nextLine();

                    ArrayList<Libro> encontrados = bibliotecaService.buscarLibros(criterio);
                    if (encontrados.isEmpty()) {
                        System.out.println("No se encontraron libros.");
                    } else {
                        for (Libro l : encontrados) {
                            System.out.println("-------------------------------------");
                            System.out.println(l.mostrarInformacion());
                        }
                    }
                    break;

                // ======= 8. HISTORIAL =======
                case 8:
                    System.out.println("\n=== HISTORIAL DE PRESTAMOS ===");
                    System.out.print("Documento del cliente: ");
                    String docHist = sc.nextLine();

                    Cliente cHist = controladorCliente.buscar(docHist);
                    if (cHist == null) {
                        System.out.println("Cliente no encontrado.");
                    } else if (cHist.getHistorialPrestamos().isEmpty()) {
                        System.out.println("El cliente no tiene prestamos registrados.");
                    } else {
                        System.out.println("Historial de " + cHist.getNombre() + ":");
                        for (Libro l : cHist.getHistorialPrestamos()) {
                            System.out.println("------------------------");
                            System.out.println(l.mostrarInformacion());
                        }
                    }
                    break;

                // ======= 9. LIBROS MÁS PRESTADOS =======
                case 9:
                    System.out.println("\n=== LIBROS MAS PRESTADOS ===");
                    ArrayList<Libro> lista = new ArrayList<>(bibliotecaService.listarLibros());
                    lista.sort((a, b) -> b.getVecesPrestado() - a.getVecesPrestado());
                    int top = Math.min(3, lista.size());
                    if (top == 0) {
                        System.out.println("No hay libros registrados.");
                    } else {
                        for (int i = 0; i < top; i++) {
                            Libro l = lista.get(i);
                            System.out.println("-------------------------");
                            System.out.println(l.mostrarInformacion());
                        }
                    }
                    break;

                // ======= 10. CONSULTAR MULTAS =======
                case 10:
                    System.out.println("\n=== CONSULTAR MULTAS ===");
                    System.out.print("Documento del cliente: ");
                    String docMulta = sc.nextLine();

                    Cliente cMulta = controladorCliente.buscar(docMulta);
                    if (cMulta == null) {
                        System.out.println("Cliente no encontrado.");
                        break;
                    }

                    System.out.println("Cliente: " + cMulta.getNombre());
                    System.out.printf("Multa pendiente: $%.0f%n", cMulta.getMultaPendiente());

                    // Mostrar si hay préstamo activo con retraso
                    for (Prestamo p : controladorPrestamo.getPrestamosActivos()) {
                        if (p.getCliente().getDocumento().equals(docMulta)) {
                            double multaProyectada = p.calcularMulta();
                            if (multaProyectada > 0) {
                                System.out.printf("⚠ Prestamo activo con retraso. Multa proyectada: $%.0f%n",
                                        multaProyectada);
                            } else {
                                System.out.println("Prestamo activo dentro del plazo. Fecha limite: "
                                        + p.getFechaLimite());
                            }
                        }
                    }
                    break;

                // ======= 11. RESERVAR LIBRO =======
                case 11:
                    System.out.println("\n=== RESERVAR LIBRO ===");
                    try {
                        System.out.print("ID del libro: ");
                        int idRes = Integer.parseInt(sc.nextLine().trim());

                        System.out.print("Documento del cliente: ");
                        String docRes = sc.nextLine();

                        Libro libroRes    = bibliotecaService.buscarLibroPorId(idRes);
                        Cliente clienteRes = controladorCliente.buscar(docRes);

                        if (libroRes == null)  { System.out.println("Libro no encontrado.");   break; }
                        if (clienteRes == null) { System.out.println("Cliente no encontrado."); break; }

                        if (libroRes.getEstado().equals(Libro.DISPONIBLE)) {
                            System.out.println("El libro está disponible. Puede solicitarlo directamente con la opcion 5.");
                            break;
                        }

                        // Verificar duplicado en cola
                        boolean yaReservado = false;
                        for (Object doc : libroRes.getColaReservas().toArray()) {
                            if (doc.toString().equals(docRes)) { yaReservado = true; break; }
                        }
                        if (yaReservado) {
                            System.out.println("Este cliente ya tiene una reserva para ese libro.");
                            break;
                        }

                        libroRes.agregarReserva(docRes);
                        bibliotecaService.guardar();
                        System.out.println("✓ Reserva registrada. Posicion en cola: "
                                + libroRes.getColaReservas().size());
                    } catch (NumberFormatException e) {
                        System.out.println("Error: ingrese un numero valido.");
                    }
                    break;

                // ======= 12. CONSULTAR RESERVAS =======
                case 12:
                    System.out.println("\n=== RESERVAS DE UN LIBRO ===");
                    try {
                        System.out.print("ID del libro: ");
                        int idConsRes = Integer.parseInt(sc.nextLine().trim());

                        Libro libroConsRes = bibliotecaService.buscarLibroPorId(idConsRes);
                        if (libroConsRes == null) {
                            System.out.println("Libro no encontrado.");
                            break;
                        }

                        System.out.println("Libro: " + libroConsRes.getTitulo());
                        System.out.println("Estado: " + libroConsRes.getEstado());

                        if (libroConsRes.getColaReservas().isEmpty()) {
                            System.out.println("No hay reservas para este libro.");
                        } else {
                            System.out.println("Cola de reservas (" + libroConsRes.getColaReservas().size() + "):");
                            int pos = 1;
                            for (Object doc : libroConsRes.getColaReservas().toArray()) {
                                Cliente cr = controladorCliente.buscar(doc.toString());
                                String nombreCr = (cr != null) ? cr.getNombre() : "Desconocido";
                                System.out.println("  " + pos + ". " + nombreCr + " [" + doc + "]");
                                pos++;
                            }
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: ingrese un numero valido.");
                    }
                    break;

                // ======= 13. REPORTE GENERAL =======
                case 13:
                    System.out.println("\n========== REPORTE GENERAL ==========");

                    ArrayList<Libro> librosR    = bibliotecaService.listarLibros();
                    ArrayList<Cliente> clientesR = controladorCliente.listarClientes();
                    ArrayList<Prestamo> prestamosR = controladorPrestamo.getListaPrestamos();
                    ArrayList<Prestamo> activosR   = controladorPrestamo.getPrestamosActivos();

                    System.out.println("Total de libros registrados : " + librosR.size());
                    System.out.println("Total de clientes           : " + clientesR.size());
                    System.out.println("Prestamos activos           : " + activosR.size());
                    System.out.println("Total de prestamos (historial): " + prestamosR.size());

                    // Cliente con más préstamos
                    Cliente topCliente = null;
                    for (Cliente c : clientesR) {
                        if (topCliente == null || c.getTotalPrestamos() > topCliente.getTotalPrestamos()) {
                            topCliente = c;
                        }
                    }
                    if (topCliente != null) {
                        System.out.println("\nCliente con mas prestamos  : "
                                + topCliente.getNombre() + " (" + topCliente.getTotalPrestamos() + " prestamos)");
                    }

                    // Libro menos solicitado (con al menos 1 préstamo)
                    Libro menosSolicitado = null;
                    for (Libro l : librosR) {
                        if (menosSolicitado == null || l.getVecesPrestado() < menosSolicitado.getVecesPrestado()) {
                            menosSolicitado = l;
                        }
                    }
                    if (menosSolicitado != null) {
                        System.out.println("Libro menos solicitado     : "
                                + menosSolicitado.getTitulo() + " (" + menosSolicitado.getVecesPrestado() + " veces)");
                    }

                    System.out.println("======================================");
                    break;

                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;

                default:
                    System.out.println("Opcion invalida.");
            }

        } while (opcion != 0);

        sc.close();
    }
}
