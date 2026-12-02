import java.math.BigDecimal;

public class ResumenReporte {

    private String tipo;
    private BigDecimal total;
    private int cantidadTransacciones;

    public ResumenReporte() {
    }

    public ResumenReporte(String tipo, BigDecimal total,
            int cantidadTransacciones) {
        this.tipo = tipo;
        this.total = total;
        this.cantidadTransacciones = cantidadTransacciones;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public int getCantidadTransacciones() {
        return cantidadTransacciones;
    }

    public void setCantidadTransacciones(int cantidadTransacciones) {
        this.cantidadTransacciones = cantidadTransacciones;
    }
}
