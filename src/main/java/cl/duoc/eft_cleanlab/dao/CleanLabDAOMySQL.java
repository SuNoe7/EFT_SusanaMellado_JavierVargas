package cl.duoc.eft_cleanlab.dao;

public class CleanLabDAOMySQL {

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





}
