package modelo;

import java.util.ArrayList;

public class Cliente {

    private String nombre;
    private String documento;
    private String telefono;
    private String direccion;
    private boolean libroPrestado;
    private double multaPendiente = 0.0;
    private int totalPrestamos = 0;
    private ArrayList<Libro> historialPrestamos = new ArrayList<>();

    public Cliente(String nombre, String documento, String telefono,
                   String direccion, boolean libroPrestado) {
        this.nombre = nombre;
        this.documento = documento;
        this.telefono = telefono;
        this.direccion = direccion;
        this.libroPrestado = libroPrestado;
    }

    public void agregarHistorial(Libro libro) {
        historialPrestamos.add(libro);
        totalPrestamos++;
    }

    public void agregarMulta(double monto) {
        multaPendiente += monto;
    }

    public void pagarMulta() {
        multaPendiente = 0;
    }

    public double getMultaPendiente() { return multaPendiente; }
    public void setMultaPendiente(double m) { this.multaPendiente = m; }

    public int getTotalPrestamos() { return totalPrestamos; }
    public void setTotalPrestamos(int t) { this.totalPrestamos = t; }

    public ArrayList<Libro> getHistorialPrestamos() { return historialPrestamos; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public boolean isLibroPrestado() { return libroPrestado; }
    public void setLibroPrestado(boolean libroPrestado) { this.libroPrestado = libroPrestado; }
}
