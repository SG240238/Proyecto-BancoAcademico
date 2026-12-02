import java.math.BigDecimal;

public class Movimiento {

    private String fecha;
    private String tipo;
    private BigDecimal monto;
    private String cuentaRelacionada;

    public Movimiento() {
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getCuentaRelacionada() {
        return cuentaRelacionada;
    }

    public void setCuentaRelacionada(String cuentaRelacionada) {
        this.cuentaRelacionada = cuentaRelacionada;
    }
}
