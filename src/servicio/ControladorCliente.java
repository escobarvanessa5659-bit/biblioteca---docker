package servicio;

import modelo.Cliente;
import java.util.ArrayList;

public class ControladorCliente {

    private ArrayList<Cliente> listaClientes;
    private Persistencia persistencia;

    public ControladorCliente(Persistencia persistencia) {
        this.persistencia = persistencia;
        this.listaClientes = persistencia.cargarClientes();
    }

    public boolean registrar(Cliente cliente) {
        if (buscar(cliente.getDocumento()) != null) return false;
        listaClientes.add(cliente);
        persistencia.guardarClientes(listaClientes);
        return true;
    }

    public Cliente buscar(String documento) {
        for (Cliente c : listaClientes) {
            if (c.getDocumento().equals(documento)) return c;
        }
        return null;
    }

    public ArrayList<Cliente> listarClientes() {
        return listaClientes;
    }

    public void guardar() {
        persistencia.guardarClientes(listaClientes);
    }
}
