package cl.duoc.eft_cleanlab.model;

public abstract class OrdenLavado {
    private String codigo;
    private Cliente cliente;
    private String entrega;
    private String tela;
    private String estado;

    public OrdenLavado(String codigo, Cliente cliente, String entrega, String tela, String estado) {
        this.setCodigo(codigo);
        this.cliente = cliente;
        this.entrega = entrega;
        this.tela = tela;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isEmpty())
            throw new IllegalArgumentException("El código es obligatorio");
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        this.entrega = entrega;
    }

    public String getTela() {
        return tela;
    }

    public void setTela(String tela) {
        this.tela = tela;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public abstract int calcularTotalOrden();

    public abstract String getNombreTipo();

    public int getTotal() {
        return calcularTotalOrden();
    }

    protected int calcularRecargoEntrega() {
        if (entrega.equals("Despacho a domicilio")) {
            return 3000;
        }
        return 0;
    }

    public boolean estaActiva() {
        return !estado.equals("ENTREGADO");
    }

    public boolean avanzarEstado() {
        if (estado.equals("RECIBIDO")) {
            estado = "LAVANDO";
        } else if (estado.equals("LAVANDO")) {
            estado = "LISTO";
        } else if (estado.equals("LISTO")) {
            estado = "ENTREGADO";
        } else {
            return false;
        }
        return true;
    }

    public boolean esDelCliente(String rut) {
        return cliente.getRut().equals(rut);
    }

    public boolean esDelCliente(Cliente otroCliente) {
        return esDelCliente(otroCliente.getRut());
    }

    @Override
    public String toString() {
        return codigo + " - " + cliente.getNombreCompleto();
    }
}
