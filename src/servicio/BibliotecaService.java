package servicio;

import modelo.Libro;
import java.util.ArrayList;

public class BibliotecaService {

    private ArrayList<Libro> listaLibros;
    private Persistencia persistencia;

    public BibliotecaService(Persistencia persistencia) {
        this.persistencia = persistencia;
        this.listaLibros = persistencia.cargarLibros();
    }

    public boolean registrarLibro(Libro libro) {
        if (libro == null) return false;
        for (Libro l : listaLibros) {
            if (l.getId() == libro.getId()) return false;
        }
        listaLibros.add(libro);
        persistencia.guardarLibros(listaLibros);
        return true;
    }

    public ArrayList<Libro> listarLibros() {
        return listaLibros;
    }

    public Libro buscarLibroPorId(int id) {
        for (Libro l : listaLibros) {
            if (l.getId() == id) return l;
        }
        return null;
    }

    public ArrayList<Libro> buscarLibros(String criterio) {
        ArrayList<Libro> resultados = new ArrayList<>();
        criterio = criterio.toLowerCase();
        for (Libro l : listaLibros) {
            if (l.getTitulo().toLowerCase().contains(criterio) ||
                l.getAutor().toLowerCase().contains(criterio) ||
                l.getCategoria().toLowerCase().contains(criterio)) {
                resultados.add(l);
            }
        }
        return resultados;
    }

    public void guardar() {
        persistencia.guardarLibros(listaLibros);
    }
}
