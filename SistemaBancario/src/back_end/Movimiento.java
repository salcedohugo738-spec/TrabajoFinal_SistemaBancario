/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Clase base de los movimientos. Clave de orden: fecha y hora + id. */
public abstract class Movimiento implements Ordenable {

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    protected String idMovimiento;
    protected LocalDateTime fechaHora;
    protected double monto;
    protected String cuentaOrigen;

    public Movimiento(String idMovimiento, LocalDateTime fechaHora, double monto, String cuentaOrigen) {
        if (idMovimiento == null || idMovimiento.trim().isEmpty()) {
            throw new IllegalArgumentException("El id del movimiento no puede estar vacio.");
        }
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora no pueden ser nulas.");
        }
        if (cuentaOrigen == null || cuentaOrigen.trim().isEmpty()) {
            throw new IllegalArgumentException("La cuenta origen no puede estar vacia.");
        }
        this.idMovimiento = idMovimiento.trim();
        this.fechaHora = fechaHora;
        this.monto = monto;
        this.cuentaOrigen = Cuenta.validarNumero(cuentaOrigen);
    }

    /** Clave cronologica: la fecha ISO ordena lexicograficamente igual que en el tiempo. */
    @Override
    public String getClave() {
        return fechaHora.format(FORMATO) + "|" + idMovimiento;
    }

    public abstract String getTipo();

    public String getIdMovimiento() {
        return idMovimiento;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getFechaHoraTexto() {
        return fechaHora.format(FORMATO);
    }

    public double getMonto() {
        return monto;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    /** Cuenta destino, vacia para los movimientos que no son transferencias. */
    public String getCuentaDestino() {
        return "";
    }

    @Override
    public String toString() {
        return "[" + idMovimiento + "] " + getTipo() + " | " + getFechaHoraTexto()
                + " | Origen: " + cuentaOrigen + " | Monto: $" + String.format("%.2f", monto);
    }
}
