package cl.duoc.eft_cleanlab.repository;

import cl.duoc.eft_cleanlab.dao.CleanLabDAO;
import cl.duoc.eft_cleanlab.dao.CleanLabDAOMySQL;
import cl.duoc.eft_cleanlab.dao.PersistenciaException;
import cl.duoc.eft_cleanlab.model.Cliente;
import cl.duoc.eft_cleanlab.model.LavadoPorKilo;
import cl.duoc.eft_cleanlab.model.OrdenLavado;
import cl.duoc.eft_cleanlab.model.Tintoreria;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

public class CleanLabRepository {
    private static final CleanLabDAO dao = new CleanLabDAOMySQL();
    private static final ObservableList<Cliente> CLIENTES = FXCollections.observableArrayList();
    private static final ObservableList<OrdenLavado> ORDENES = FXCollections.observableArrayList();

    private static final int MAX_ACTIVAS_POR_CLIENTE = 4;

    private static final int MAX_KILO = 20;
    private static final int MAX_TINTORERIA = 15;
    private static final int MAX_CAMA = 10;

    private CleanLabRepository() {
    }

    public static ObservableList<Cliente> getClientes() {
        return CLIENTES;
    }

    public static void cargarDatos() throws PersistenciaException {
        CLIENTES.setAll(dao.listarClientes());
        ORDENES.setAll(dao.listarOrdenes());
    }

    public static void agregarCliente(Cliente cliente) throws PersistenciaException {
        if (buscarCliente(cliente.getRut()) != null) {
            throw new PersistenciaException("Ya existe un cliente con el RUT " + cliente.getRut());
        }
        dao.insertarCliente(cliente);
        CLIENTES.setAll(dao.listarClientes());
    }

    public static void actualizarCliente(Cliente cliente) throws PersistenciaException {
        dao.actualizarCliente(cliente);
        CLIENTES.setAll(dao.listarClientes());
        ORDENES.setAll(dao.listarOrdenes());
    }

    public static void eliminarCliente(String rut) throws PersistenciaException {
        for (OrdenLavado orden : ORDENES) {
            if (orden.esDelCliente(rut)) {
                throw new PersistenciaException("No se puede eliminar: el cliente tiene órdenes registradas");
            }
        }
        dao.eliminarCliente(rut);
        CLIENTES.setAll(dao.listarClientes());
    }

    public static Cliente buscarCliente(String rut) {
        for (Cliente c : CLIENTES) {
            if (c.getRut().equals(rut)) {
                return c;
            }
        }
        return null;
    }

    public static List<Cliente> filtrarClientes(String texto) {
        String buscado = texto.trim().toLowerCase();
        List<Cliente> resultado = new ArrayList<>();
        for (Cliente c : CLIENTES) {
            if (c.getRut().toLowerCase().contains(buscado)
                    || c.getNombreCompleto().toLowerCase().contains(buscado)) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public static void agregarOrden(OrdenLavado orden) throws PersistenciaException {
        if (buscarOrden(orden.getCodigo()) != null) {
            throw new PersistenciaException("Ya existe una orden con el código " + orden.getCodigo());
        }
        int activasCliente = contarActivasDeCliente(orden.getCliente());
        if (activasCliente >= MAX_ACTIVAS_POR_CLIENTE) {
            throw new PersistenciaException("El cliente ya tiene " + MAX_ACTIVAS_POR_CLIENTE
                    + " órdenes activas (no entregadas)");
        }
        int limite;
        if (orden instanceof LavadoPorKilo) {
            limite = MAX_KILO;
        } else if (orden instanceof Tintoreria) {
            limite = MAX_TINTORERIA;
        } else {
            limite = MAX_CAMA;
        }
        int activasTipo = contarActivasDelTipo(orden);
        if (activasTipo >= limite) {
            throw new PersistenciaException("La planta no tiene capacidad para más órdenes de tipo "
                    + orden.getNombreTipo() + " (máximo " + limite + " sin entregar)");
        }

        dao.insertarOrden(orden);
        ORDENES.setAll(dao.listarOrdenes());
    }

    public static void actualizarOrden(OrdenLavado orden) throws PersistenciaException {
        dao.actualizarOrden(orden);
        ORDENES.setAll(dao.listarOrdenes());
    }
    public static void avanzarEstado(OrdenLavado orden) throws PersistenciaException {
        String estadoAnterior = orden.getEstado();
        if (!orden.avanzarEstado()) {
            throw new PersistenciaException("La orden ya fue ENTREGADA");
        }
        try {
            dao.actualizarOrden(orden);
        } catch (PersistenciaException e) {
            orden.setEstado(estadoAnterior);   // se deja como estaba
            throw new PersistenciaException("No se pudo guardar el nuevo estado", e);
        }
        ORDENES.setAll(dao.listarOrdenes());
    }

    public static void eliminarOrden(String codigo) throws PersistenciaException {
        dao.eliminarOrden(codigo);
        ORDENES.setAll(dao.listarOrdenes());
    }
    public static OrdenLavado buscarOrden(String codigo) {
        for (OrdenLavado o : ORDENES) {
            if (o.getCodigo().equals(codigo)) {
                return o;
            }
        }
        return null;
    }
    public static List<OrdenLavado> filtrarOrdenes(String texto) {
        String buscado = texto.trim().toLowerCase();
        List<OrdenLavado> resultado = new ArrayList<>();
        for (OrdenLavado o : ORDENES) {
            if (o.getCodigo().toLowerCase().contains(buscado)
                    || o.getCliente().getRut().toLowerCase().contains(buscado)
                    || o.getCliente().getNombreCompleto().toLowerCase().contains(buscado)) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    private static int contarActivasDeCliente(Cliente cliente) {
        int cantidad = 0;
        for (OrdenLavado o : ORDENES) {
            if (o.esDelCliente(cliente) && o.estaActiva()) {
                cantidad++;
            }
        }
        return cantidad;
    }
    private static int contarActivasDelTipo(OrdenLavado nueva) {
        int cantidad = 0;
        for (OrdenLavado o : ORDENES) {
            if (o.getNombreTipo().equals(nueva.getNombreTipo()) && o.estaActiva()) {
                cantidad++;
            }
        }
        return cantidad;
    }

}
