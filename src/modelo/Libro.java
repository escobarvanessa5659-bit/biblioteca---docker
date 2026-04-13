package modelo;

import java.util.LinkedList;
import java.util.Queue;

public class Libro {

    public static final String DISPONIBLE = "Disponible";
    public static final String PRESTADO = "Prestado";
    public static final String DADO_BAJA = "Dado de Baja";

    private int id;
    private String titulo;
    private String autor;
    private String editorial;
    private int anioPublicacion;
    private String categoria;
    private String estado;
    private int vecesPrestado = 0;
    private Queue<String> colaReservas = new LinkedList<>(); // documentos de clientes

    public Libro(int id, String titulo, String autor, String editorial,
                 int anioPublicacion, String categoria, String estado) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
        this.categoria = categoria;
        this.estado = estado;
    }

    public void incrementarPrestamos() {
        vecesPrestado++;
    }

    public int getVecesPrestado() {
        return vecesPrestado;
    }

    public void setVecesPrestado(int v) {
        this.vecesPrestado = v;
    }

    public void cambiarEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
    }

    // --- Reservas ---
    public void agregarReserva(String documentoCliente) {
        colaReservas.add(documentoCliente);
    }

    public String siguienteReserva() {
        return colaReservas.poll(); // retira y devuelve el primero
    }

    public Queue<String> getColaReservas() {
        return colaReservas;
    }

    public boolean tieneReservas() {
        return !colaReservas.isEmpty();
    }

    // --- Info ---
    public String mostrarInformacion() {
        return "ID: " + id +
               "\nTitulo: " + titulo +
               "\nAutor: " + autor +
               "\nEditorial: " + editorial +
               "\nAño: " + anioPublicacion +
               "\nCategoria: " + categoria +
               "\nEstado: " + estado +
               "\nVeces prestado: " + vecesPrestado +
               "\nReservas en espera: " + colaReservas.size();
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getEditorial() { return editorial; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public String getCategoria() { return categoria; }
    public String getEstado() { return estado; }
}
