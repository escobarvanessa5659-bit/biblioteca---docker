package servicio;

import modelo.Cliente;
import modelo.Libro;
import modelo.Prestamo;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Maneja la persistencia de datos en archivos JSON simples.
 * No requiere librerías externas.
 */
public class Persistencia {

    private static final String DIR = System.getProperty("data.dir", "data");
    private static final String LIBROS_FILE    = DIR + "/libros.json";
    private static final String CLIENTES_FILE  = DIR + "/clientes.json";
    private static final String PRESTAMOS_FILE = DIR + "/prestamos.json";

    public Persistencia() {
        try {
            Files.createDirectories(Paths.get(DIR));
        } catch (IOException e) {
            System.err.println("No se pudo crear el directorio de datos: " + e.getMessage());
        }
    }

    // ===================== LIBROS =====================
    public void guardarLibros(ArrayList<Libro> libros) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < libros.size(); i++) {
            Libro l = libros.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(l.getId()).append(",\n");
            sb.append("    \"titulo\": \"").append(esc(l.getTitulo())).append("\",\n");
            sb.append("    \"autor\": \"").append(esc(l.getAutor())).append("\",\n");
            sb.append("    \"editorial\": \"").append(esc(l.getEditorial())).append("\",\n");
            sb.append("    \"anio\": ").append(l.getAnioPublicacion()).append(",\n");
            sb.append("    \"categoria\": \"").append(esc(l.getCategoria())).append("\",\n");
            sb.append("    \"estado\": \"").append(esc(l.getEstado())).append("\",\n");
            sb.append("    \"vecesPrestado\": ").append(l.getVecesPrestado()).append(",\n");
            // Cola de reservas
            sb.append("    \"reservas\": [");
            Object[] reservas = l.getColaReservas().toArray();
            for (int r = 0; r < reservas.length; r++) {
                sb.append("\"").append(esc(reservas[r].toString())).append("\"");
                if (r < reservas.length - 1) sb.append(", ");
            }
            sb.append("]\n");
            sb.append("  }");
            if (i < libros.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        escribir(LIBROS_FILE, sb.toString());
    }

    public ArrayList<Libro> cargarLibros() {
        ArrayList<Libro> lista = new ArrayList<>();
        String contenido = leer(LIBROS_FILE);
        if (contenido == null || contenido.isBlank()) return lista;

        String[] bloques = contenido.split("\\{");
        for (String bloque : bloques) {
            if (!bloque.contains("\"id\"")) continue;
            try {
                int id       = Integer.parseInt(extraer(bloque, "id"));
                String titulo    = extraer(bloque, "titulo");
                String autor     = extraer(bloque, "autor");
                String editorial = extraer(bloque, "editorial");
                int anio     = Integer.parseInt(extraer(bloque, "anio"));
                String categoria = extraer(bloque, "categoria");
                String estado    = extraer(bloque, "estado");
                int veces    = Integer.parseInt(extraer(bloque, "vecesPrestado"));

                Libro libro = new Libro(id, titulo, autor, editorial, anio, categoria, estado);
                libro.setVecesPrestado(veces);

                // Cargar reservas
                String reservasStr = extraerArray(bloque, "reservas");
                if (!reservasStr.isBlank()) {
                    for (String doc : reservasStr.split(",")) {
                        String d = doc.replace("\"", "").trim();
                        if (!d.isEmpty()) libro.agregarReserva(d);
                    }
                }
                lista.add(libro);
            } catch (Exception e) {
                // bloque malformado, ignorar
            }
        }
        return lista;
    }

    // ===================== CLIENTES =====================
    public void guardarClientes(ArrayList<Cliente> clientes) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            sb.append("  {\n");
            sb.append("    \"nombre\": \"").append(esc(c.getNombre())).append("\",\n");
            sb.append("    \"documento\": \"").append(esc(c.getDocumento())).append("\",\n");
            sb.append("    \"telefono\": \"").append(esc(c.getTelefono())).append("\",\n");
            sb.append("    \"direccion\": \"").append(esc(c.getDireccion())).append("\",\n");
            sb.append("    \"libroPrestado\": ").append(c.isLibroPrestado()).append(",\n");
            sb.append("    \"multaPendiente\": ").append(c.getMultaPendiente()).append(",\n");
            sb.append("    \"totalPrestamos\": ").append(c.getTotalPrestamos()).append("\n");
            sb.append("  }");
            if (i < clientes.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        escribir(CLIENTES_FILE, sb.toString());
    }

    public ArrayList<Cliente> cargarClientes() {
        ArrayList<Cliente> lista = new ArrayList<>();
        String contenido = leer(CLIENTES_FILE);
        if (contenido == null || contenido.isBlank()) return lista;

        String[] bloques = contenido.split("\\{");
        for (String bloque : bloques) {
            if (!bloque.contains("\"documento\"")) continue;
            try {
                String nombre    = extraer(bloque, "nombre");
                String documento = extraer(bloque, "documento");
                String telefono  = extraer(bloque, "telefono");
                String direccion = extraer(bloque, "direccion");
                boolean prestado = Boolean.parseBoolean(extraer(bloque, "libroPrestado"));
                double multa     = Double.parseDouble(extraer(bloque, "multaPendiente"));
                int totalP       = Integer.parseInt(extraer(bloque, "totalPrestamos"));

                Cliente cliente = new Cliente(nombre, documento, telefono, direccion, prestado);
                cliente.setMultaPendiente(multa);
                cliente.setTotalPrestamos(totalP);
                lista.add(cliente);
            } catch (Exception e) {
                // ignorar
            }
        }
        return lista;
    }

    // ===================== PRESTAMOS =====================
    public void guardarPrestamos(ArrayList<Prestamo> prestamos,
                                  ArrayList<Libro> libros,
                                  ArrayList<Cliente> clientes) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < prestamos.size(); i++) {
            Prestamo p = prestamos.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(p.getId()).append(",\n");
            sb.append("    \"libroId\": ").append(p.getLibro().getId()).append(",\n");
            sb.append("    \"clienteDoc\": \"").append(esc(p.getCliente().getDocumento())).append("\",\n");
            sb.append("    \"fechaPrestamo\": \"").append(p.getFechaPrestamo()).append("\",\n");
            sb.append("    \"fechaLimite\": \"").append(p.getFechaLimite()).append("\",\n");
            sb.append("    \"fechaDevolucion\": \"").append(p.getFechaDevolucion() != null ? p.getFechaDevolucion() : "").append("\",\n");
            sb.append("    \"activo\": ").append(p.isActivo()).append("\n");
            sb.append("  }");
            if (i < prestamos.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        escribir(PRESTAMOS_FILE, sb.toString());
    }

    public ArrayList<Prestamo> cargarPrestamos(ArrayList<Libro> libros,
                                                ArrayList<Cliente> clientes) {
        ArrayList<Prestamo> lista = new ArrayList<>();
        String contenido = leer(PRESTAMOS_FILE);
        if (contenido == null || contenido.isBlank()) return lista;

        String[] bloques = contenido.split("\\{");
        for (String bloque : bloques) {
            if (!bloque.contains("\"libroId\"")) continue;
            try {
                int id         = Integer.parseInt(extraer(bloque, "id"));
                int libroId    = Integer.parseInt(extraer(bloque, "libroId"));
                String docCli  = extraer(bloque, "clienteDoc");
                LocalDate fp   = LocalDate.parse(extraer(bloque, "fechaPrestamo"));
                LocalDate fl   = LocalDate.parse(extraer(bloque, "fechaLimite"));
                String fdStr   = extraer(bloque, "fechaDevolucion");
                LocalDate fd   = fdStr.isEmpty() ? null : LocalDate.parse(fdStr);
                boolean activo = Boolean.parseBoolean(extraer(bloque, "activo"));

                Libro libro    = buscarLibro(libros, libroId);
                Cliente cliente = buscarCliente(clientes, docCli);

                if (libro == null || cliente == null) continue;

                Prestamo p = new Prestamo(id, libro, cliente, fp, fl, fd, activo);
                lista.add(p);
            } catch (Exception e) {
                // ignorar
            }
        }
        return lista;
    }

    // ===================== UTILIDADES =====================
    private void escribir(String ruta, String contenido) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            bw.write(contenido);
        } catch (IOException e) {
            System.err.println("Error guardando " + ruta + ": " + e.getMessage());
        }
    }

    private String leer(String ruta) {
        try {
            return new String(Files.readAllBytes(Paths.get(ruta)));
        } catch (IOException e) {
            return null;
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /** Extrae el valor de un campo simple: "campo": "valor" o "campo": numero */
    private String extraer(String bloque, String campo) {
        String buscar = "\"" + campo + "\":";
        int idx = bloque.indexOf(buscar);
        if (idx < 0) return "";
        String resto = bloque.substring(idx + buscar.length()).trim();
        if (resto.startsWith("\"")) {
            int fin = resto.indexOf("\"", 1);
            return resto.substring(1, fin < 0 ? resto.length() : fin);
        } else {
            // número o booleano
            StringBuilder val = new StringBuilder();
            for (char c : resto.toCharArray()) {
                if (c == ',' || c == '\n' || c == '}') break;
                val.append(c);
            }
            return val.toString().trim();
        }
    }

    /** Extrae el contenido de un array JSON simple */
    private String extraerArray(String bloque, String campo) {
        String buscar = "\"" + campo + "\": [";
        int idx = bloque.indexOf(buscar);
        if (idx < 0) {
            buscar = "\"" + campo + "\":[";
            idx = bloque.indexOf(buscar);
        }
        if (idx < 0) return "";
        int inicio = bloque.indexOf("[", idx) + 1;
        int fin    = bloque.indexOf("]", inicio);
        if (fin < 0) return "";
        return bloque.substring(inicio, fin).trim();
    }

    private Libro buscarLibro(ArrayList<Libro> libros, int id) {
        for (Libro l : libros) if (l.getId() == id) return l;
        return null;
    }

    private Cliente buscarCliente(ArrayList<Cliente> clientes, String doc) {
        for (Cliente c : clientes) if (c.getDocumento().equals(doc)) return c;
        return null;
    }
}
