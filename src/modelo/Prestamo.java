package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Prestamo {

    private static final double MULTA_POR_DIA = 500.0; // $500 por día de retraso
    private static final int DIAS_LIMITE = 7;           // 7 días para devolver

    private int id;
    private Libro libro;
    private Cliente cliente;
    private LocalDate fechaPrestamo;
    private LocalDate fechaLimite;
    private LocalDate fechaDevolucion;
    private boolean activo;

    public Prestamo(int id, Libro libro, Cliente cliente) {
        this.id = id;
        this.libro = libro;
        this.cliente = cliente;
        this.fechaPrestamo = LocalDate.now();
        this.fechaLimite = fechaPrestamo.plusDays(DIAS_LIMITE);
        this.activo = true;
    }

    // Constructor para cargar desde JSON (persistencia)
    public Prestamo(int id, Libro libro, Cliente cliente,
                    LocalDate fechaPrestamo, LocalDate fechaLimite,
                    LocalDate fechaDevolucion, boolean activo) {
        this.id = id;
        this.libro = libro;
        this.cliente = cliente;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaLimite;
        this.fechaDevolucion = fechaDevolucion;
        this.activo = activo;
    }

    public double calcularMulta() {
        LocalDate referencia = (fechaDevolucion != null) ? fechaDevolucion : LocalDate.now();
        long diasRetraso = ChronoUnit.DAYS.between(fechaLimite, referencia);
        if (diasRetraso > 0) {
            return diasRetraso * MULTA_POR_DIA;
        }
        return 0.0;
    }

    public void registrarDevolucion() {
        this.fechaDevolucion = LocalDate.now();
        this.activo = false;
    }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getId() { return id; }
    public Libro getLibro() { return libro; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate f) { this.fechaDevolucion = f; }
    public void setFechaPrestamo(LocalDate f) { this.fechaPrestamo = f; }
    public void setFechaLimite(LocalDate f) { this.fechaLimite = f; }
}
