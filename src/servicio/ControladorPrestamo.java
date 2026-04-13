package servicio;

import modelo.Cliente;
import modelo.Libro;
import modelo.Prestamo;

import java.util.ArrayList;

public class ControladorPrestamo {

    private ArrayList<Prestamo> listaPrestamos;
    private Persistencia persistencia;
    private BibliotecaService bibliotecaService;
    private ControladorCliente controladorCliente;

    public ControladorPrestamo(Persistencia persistencia,
                                BibliotecaService bibliotecaService,
                                ControladorCliente controladorCliente) {
        this.persistencia        = persistencia;
        this.bibliotecaService   = bibliotecaService;
        this.controladorCliente  = controladorCliente;
        this.listaPrestamos = persistencia.cargarPrestamos(
            bibliotecaService.listarLibros(),
            controladorCliente.listarClientes()
        );
    }

    public String registrarPrestamo(Libro libro, Cliente cliente) {
        if (!libro.getEstado().equals(Libro.DISPONIBLE)) {
            return "El libro no está disponible. Puede reservarlo con la opción 11.";
        }
        if (cliente.isLibroPrestado()) {
            return "El cliente ya tiene un libro prestado.";
        }

        Prestamo nuevo = new Prestamo(listaPrestamos.size() + 1, libro, cliente);
        listaPrestamos.add(nuevo);

        libro.cambiarEstado(Libro.PRESTADO);
        cliente.setLibroPrestado(true);
        cliente.agregarHistorial(libro);
        libro.incrementarPrestamos();

        guardar();
        return "Prestamo registrado. Fecha limite de devolucion: " + nuevo.getFechaLimite();
    }

    public String registrarDevolucion(Prestamo prestamo) {
        prestamo.registrarDevolucion();

        double multa = prestamo.calcularMulta();
        if (multa > 0) {
            prestamo.getCliente().agregarMulta(multa);
            System.out.println("⚠ Devolucion con retraso. Multa generada: $" + multa);
        }

        prestamo.getLibro().cambiarEstado(Libro.DISPONIBLE);
        prestamo.getCliente().setLibroPrestado(false);

        // Avisar siguiente en reserva
        String msg = "Devolucion registrada correctamente.";
        if (prestamo.getLibro().tieneReservas()) {
            String siguiente = prestamo.getLibro().siguienteReserva();
            msg += "\n📢 Aviso: El cliente con documento [" + siguiente +
                   "] tiene reserva para este libro. ¡Notificarle!";
        }

        guardar();
        return msg;
    }

    public ArrayList<Prestamo> getListaPrestamos() {
        return listaPrestamos;
    }

    public ArrayList<Prestamo> getPrestamosActivos() {
        ArrayList<Prestamo> activos = new ArrayList<>();
        for (Prestamo p : listaPrestamos) {
            if (p.isActivo()) activos.add(p);
        }
        return activos;
    }

    private void guardar() {
        persistencia.guardarPrestamos(
            listaPrestamos,
            bibliotecaService.listarLibros(),
            controladorCliente.listarClientes()
        );
        bibliotecaService.guardar();
        controladorCliente.guardar();
    }
}
