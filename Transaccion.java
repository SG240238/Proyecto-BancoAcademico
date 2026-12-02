import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaccion {

    private int idTransaccion;
    private int idCuenta;
    private String numeroCuenta;
    private String tipo;
    private BigDecimal monto;
    private Integer idCuentaRelacionada;
    private String numeroCuentaRelacionada;
    private Timestamp fecha;

    public Transaccion() {
    }

    public int getIdTransaccion() {
        return idTransaccion;
    }

    public void setIdTransaccion(int idTransaccion) {
        this.idTransaccion = idTransaccion;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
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

    public Integer getIdCuentaRelacionada() {
        return idCuentaRelacionada;
    }

    public void setIdCuentaRelacionada(Integer idCuentaRelacionada) {
        this.idCuentaRelacionada = idCuentaRelacionada;
    }

    public String getNumeroCuentaRelacionada() {
        return numeroCuentaRelacionada;
    }

    public void setNumeroCuentaRelacionada(String numeroCuentaRelacionada) {
        this.numeroCuentaRelacionada = numeroCuentaRelacionada;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }
}
