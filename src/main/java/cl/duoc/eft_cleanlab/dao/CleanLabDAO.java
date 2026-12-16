package cl.duoc.eft_cleanlab.dao;

import cl.duoc.eft_cleanlab.model.Cliente;
import cl.duoc.eft_cleanlab.model.OrdenLavado;

import java.util.List;

public interface CleanLabDAO {

    List<Cliente> listarClientes() throws PersistenciaException;
    void insertarCliente(Cliente cliente) throws PersistenciaException;
    void actualizarCliente(Cliente cliente) throws PersistenciaException;
    void eliminarCliente(String rut) throws PersistenciaException;


    List<OrdenLavado> listarOrdenes() throws PersistenciaException;
    void insertarOrden(OrdenLavado orden) throws PersistenciaException;
    void actualizarOrden(OrdenLavado orden) throws PersistenciaException;
    void eliminarOrden(String codigo) throws PersistenciaException;

}
