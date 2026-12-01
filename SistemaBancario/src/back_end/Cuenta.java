/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

/** Cuenta bancaria. Clave de orden: numero de cuenta (10 digitos). */
public class Cuenta implements Ordenable {

    private String numeroCuenta;
    private String curpCliente;
    private String estado;
    private double saldo;

    public Cuenta(String numeroCuenta, String curpCliente, String estado, double saldo) {
        setNumeroCuenta(numeroCuenta);
        setCurpCliente(curpCliente);
        setEstado(estado);
        setSaldo(saldo);
    }

    public static String validarNumero(String numero) {
        if (numero == null) {
            throw new IllegalArgumentException("El numero de cuenta no puede estar vacio.");
        }
        String limpio = numero.trim();
        if (!limpio.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("El numero de cuenta debe tener 10 digitos.");
        }
        return limpio;
    }

    @Override
    public String getClave() {
        return numeroCuenta;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = validarNumero(numeroCuenta);
    }

    public String getCurpCliente() {
        return curpCliente;
    }

    public void setCurpCliente(String curpCliente) {
        this.curpCliente = Cliente.validarCurp(curpCliente);
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado de la cuenta no puede estar vacio.");
        }
        this.estado = estado.trim();
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        if (Double.isNaN(saldo) || Double.isInfinite(saldo) || saldo < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo.");
        }
        this.saldo = saldo;
    }

    /** Suma un monto al saldo (deposito o reversion). */
    public void abonar(double monto) {
        setSaldo(saldo + monto);
    }

    /** Resta un monto al saldo. Lanza excepcion si no hay saldo suficiente. */
    public void cargar(double monto) {
        if (monto > saldo) {
            throw new IllegalArgumentException("Saldo insuficiente en la cuenta " + numeroCuenta + ".");
        }
        setSaldo(saldo - monto);
    }

    @Override
    public String toString() {
        return "[" + numeroCuenta + "] CURP: " + curpCliente
                + " | Estado: " + estado + " | Saldo: $" + String.format("%.2f", saldo);
    }
}
