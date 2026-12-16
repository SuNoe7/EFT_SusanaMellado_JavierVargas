package cl.duoc.eft_cleanlab.dao;

import cl.duoc.eft_cleanlab.database.ConexionBD;
import cl.duoc.eft_cleanlab.model.Cliente;
import cl.duoc.eft_cleanlab.model.LavadoPorKilo;
import cl.duoc.eft_cleanlab.model.OrdenLavado;
import cl.duoc.eft_cleanlab.model.RopaDeCama;
import cl.duoc.eft_cleanlab.model.Tintoreria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class CleanLabDAOMySQL implements CleanLabDAO{

    @Override
    public List<Cliente> listarClientes() throws PersistenciaException {
        List<Cliente> listaClientes = new ArrayList<>();

        String sql = "SELECT rut, nombre, telefono, direccion FROM cliente ORDER BY nombre";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                listaClientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("direccion")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes desde la base de datos", e);
        }
        return listaClientes;
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente(rut, nombre, telefono, direccion) VALUES (?,?,?,?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar el cliente");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el cliente en la base de datos", e);
        }
    }

    @Override
    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre=?, telefono=?, direccion=? WHERE rut=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el cliente a actualizar");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente en la base de datos", e);
        }
    }

    @Override
    public void eliminarCliente(String rut) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE rut=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el cliente a eliminar");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente de la base de datos", e);
        }
    }

    @Override
    public List<OrdenLavado> listarOrdenes() throws PersistenciaException {
        List<Cliente> listaClientes = listarClientes();
        List<OrdenLavado> listaOrdenes = new ArrayList<>();

        String sql = "SELECT * FROM orden ORDER BY codigo";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int tipo;
            while (rs.next()) {
                Cliente cliente = buscarClientePorRut(listaClientes, rs.getString("rut_cliente"));
                tipo = rs.getInt("id_tipo");
                if (tipo == 1) {
                    listaOrdenes.add(new LavadoPorKilo(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("entrega"),
                            rs.getString("tela"),
                            rs.getString("estado"),
                            rs.getInt("peso_kg"),
                            rs.getBoolean("suavizante")
                    ));
                } else if (tipo == 2) {
                    listaOrdenes.add(new Tintoreria(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("entrega"),
                            rs.getString("tela"),
                            rs.getString("estado"),
                            rs.getInt("prendas"),
                            rs.getString("tipo_prenda")
                    ));
                } else if (tipo == 3) {
                    listaOrdenes.add(new RopaDeCama(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("entrega"),
                            rs.getString("tela"),
                            rs.getString("estado"),
                            rs.getInt("piezas"),
                            rs.getString("tamano")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las órdenes desde la base de datos", e);
        }
        return listaOrdenes;
    }

    @Override
    public void insertarOrden(OrdenLavado orden) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            int filas = 0;
            if (orden instanceof LavadoPorKilo) {
                LavadoPorKilo kilo = (LavadoPorKilo) orden;
                String sql = "INSERT INTO orden(codigo, rut_cliente, entrega, tela, estado, peso_kg, suavizante, id_tipo) VALUES (?,?,?,?,?,?,?,1)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, orden.getCodigo());
                ps.setString(2, orden.getCliente().getRut());
                ps.setString(3, orden.getEntrega());
                ps.setString(4, orden.getTela());
                ps.setString(5, orden.getEstado());
                ps.setInt(6, kilo.getPesoKg());
                ps.setBoolean(7, kilo.isSuavizante());
                filas = ps.executeUpdate();
            } else if (orden instanceof Tintoreria) {
                Tintoreria seco = (Tintoreria) orden;
                String sql = "INSERT INTO orden(codigo, rut_cliente, entrega, tela, estado, prendas, tipo_prenda, id_tipo) VALUES (?,?,?,?,?,?,?,2)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, orden.getCodigo());
                ps.setString(2, orden.getCliente().getRut());
                ps.setString(3, orden.getEntrega());
                ps.setString(4, orden.getTela());
                ps.setString(5, orden.getEstado());
                ps.setInt(6, seco.getPrendas());
                ps.setString(7, seco.getTipoPrenda());
                filas = ps.executeUpdate();
            } else if (orden instanceof RopaDeCama) {
                RopaDeCama cama = (RopaDeCama) orden;
                String sql = "INSERT INTO orden(codigo, rut_cliente, entrega, tela, estado, piezas, tamano, id_tipo) VALUES (?,?,?,?,?,?,?,3)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, orden.getCodigo());
                ps.setString(2, orden.getCliente().getRut());
                ps.setString(3, orden.getEntrega());
                ps.setString(4, orden.getTela());
                ps.setString(5, orden.getEstado());
                ps.setInt(6, cama.getPiezas());
                ps.setString(7, cama.getTamano());
                filas = ps.executeUpdate();
            }
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar la orden");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la orden en la base de datos", e);
        }
    }

    @Override
    public void actualizarOrden(OrdenLavado orden) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            int filas = 0;
            if (orden instanceof LavadoPorKilo) {
                LavadoPorKilo kilo = (LavadoPorKilo) orden;
                String sql = "UPDATE orden SET entrega=?, tela=?, estado=?, peso_kg=?, suavizante=? WHERE codigo=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, orden.getEntrega());
                ps.setString(2, orden.getTela());
                ps.setString(3, orden.getEstado());
                ps.setInt(4, kilo.getPesoKg());
                ps.setBoolean(5, kilo.isSuavizante());
                ps.setString(6, orden.getCodigo());
                filas = ps.executeUpdate();
            } else if (orden instanceof Tintoreria) {
                Tintoreria seco = (Tintoreria) orden;
                String sql = "UPDATE orden SET entrega=?, tela=?, estado=?, prendas=?, tipo_prenda=? WHERE codigo=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, orden.getEntrega());
                ps.setString(2, orden.getTela());
                ps.setString(3, orden.getEstado());
                ps.setInt(4, seco.getPrendas());
                ps.setString(5, seco.getTipoPrenda());
                ps.setString(6, orden.getCodigo());
                filas = ps.executeUpdate();
            } else if (orden instanceof RopaDeCama) {
                RopaDeCama cama = (RopaDeCama) orden;
                String sql = "UPDATE orden SET entrega=?, tela=?, estado=?, piezas=?, tamano=? WHERE codigo=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, orden.getEntrega());
                ps.setString(2, orden.getTela());
                ps.setString(3, orden.getEstado());
                ps.setInt(4, cama.getPiezas());
                ps.setString(5, cama.getTamano());
                ps.setString(6, orden.getCodigo());
                filas = ps.executeUpdate();
            }
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la orden a actualizar");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la orden en la base de datos", e);
        }
    }

    @Override
    public void eliminarOrden(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM orden WHERE codigo=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la orden a eliminar");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la orden de la base de datos", e);
        }
    }

    private Cliente buscarClientePorRut(List<Cliente> listaClientes, String rut) {
        for (Cliente cliente : listaClientes) {
            if (cliente.getRut().equals(rut)) {
                return cliente;
            }
        }
        return null;
    }




}
