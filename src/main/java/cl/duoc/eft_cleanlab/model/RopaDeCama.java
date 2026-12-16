package cl.duoc.eft_cleanlab.model;

public class RopaDeCama extends OrdenLavado implements Etiquetable {

    private int piezas;
    private String tamano;

    public RopaDeCama(String codigo, Cliente cliente, String entrega, String tela, String estado,
                      int piezas, String tamano) {
        super(codigo, cliente, entrega, tela, estado);
        this.setPiezas(piezas);
        this.tamano = tamano;
    }

    public int getPiezas() {
        return piezas;
    }

    public void setPiezas(int piezas) {
        if (piezas <= 0)
            throw new IllegalArgumentException("Las piezas deben ser mayor que 0");
        this.piezas = piezas;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    @Override
    public int calcularTotalOrden() {
        int total = 8000 * piezas;
        if (tamano.equals("King")) {
            total = total + 3000;
        }
        return total + calcularRecargoEntrega();
    }

    @Override
    public String getNombreTipo() {
        return "Ropa de cama";
    }

    @Override
    public String generarEtiquetaInterna() {
        return getCodigo() + " | CAMA | " + piezas + " x " + tamano + " | " + getEntrega();
    }

    @Override
    public int calcularTiempoEstimadoHoras() {
        if (tamano.equals("King")) {
            return 48;
        }
        return 36;
    }
}
