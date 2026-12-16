package cl.duoc.eft_cleanlab.model;

public class Tintoreria extends OrdenLavado implements Etiquetable {

    private int prendas;
    private String tipoPrenda;

    public Tintoreria(String codigo, Cliente cliente, String entrega, String tela, String estado,
                      int prendas, String tipoPrenda) {
        super(codigo, cliente, entrega, tela, estado);
        this.setPrendas(prendas);
        this.tipoPrenda = tipoPrenda;
    }

    public int getPrendas() {
        return prendas;
    }

    public void setPrendas(int prendas) {
        if (prendas <= 0)
            throw new IllegalArgumentException("Las prendas deben ser mayor que 0");
        this.prendas = prendas;
    }

    public String getTipoPrenda() {
        return tipoPrenda;
    }

    public void setTipoPrenda(String tipoPrenda) {
        this.tipoPrenda = tipoPrenda;
    }

    @Override
    public int calcularTotalOrden() {
        int total = 6000 * prendas;
        if (tipoPrenda.equals("Vestido de fiesta") || tipoPrenda.equals("Abrigo")) {
            total = total + 2000;
        }
        return total + calcularRecargoEntrega();
    }

    @Override
    public String getNombreTipo() {
        return "Tintorería en seco";
    }

    @Override
    public String generarEtiquetaInterna() {
        return getCodigo() + " | SECO | " + prendas + " x " + tipoPrenda + " | " + getEntrega();
    }

    @Override
    public int calcularTiempoEstimadoHoras() {
        if (tipoPrenda.equals("Vestido de fiesta")) {
            return 72;
        }
        return 48;
    }
}
