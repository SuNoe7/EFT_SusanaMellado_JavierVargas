package cl.duoc.eft_cleanlab.model;

public class LavadoPorKilo extends OrdenLavado implements Etiquetable{
    private int pesoKg;
    private boolean suavizante;

    public LavadoPorKilo(String codigo, Cliente cliente, String entrega, String tela, String estado,
                         int pesoKg, boolean suavizante) {
        super(codigo, cliente, entrega, tela, estado);
        this.setPesoKg(pesoKg);
        this.suavizante = suavizante;
    }

    public int getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(int pesoKg) {
        if (pesoKg <= 0)
            throw new IllegalArgumentException("El peso debe ser mayor que 0");
        this.pesoKg = pesoKg;
    }

    public boolean isSuavizante() {
        return suavizante;
    }

    public void setSuavizante(boolean suavizante) {
        this.suavizante = suavizante;
    }

    @Override
    public int calcularTotalOrden() {
        int total = 2500 * pesoKg;
        if (suavizante) {
            total = total + 1500;
        }
        return total + calcularRecargoEntrega();
    }

    @Override
    public String getNombreTipo() {
        return "Lavado por kilo";
    }

    @Override
    public String generarEtiquetaInterna() {
        String texto = getCodigo() + " | KILO | " + pesoKg + " kg";
        if (suavizante) {
            texto = texto + " | Suavizante";
        }
        return texto + " | " + getEntrega();
    }

    @Override
    public int calcularTiempoEstimadoHoras() {
        if (pesoKg > 15) {
            return 48;
        }
        return 24;
    }
}
