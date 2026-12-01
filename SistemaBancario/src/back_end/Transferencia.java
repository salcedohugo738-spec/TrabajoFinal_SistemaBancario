/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import java.time.LocalDateTime;

/** Transferencia entre dos cuentas distintas. */
public class Transferencia extends Movimiento {

    private String cuentaDestino;

    public Transferencia(String idMovimiento, LocalDateTime fechaHora, double monto,
            String cuentaOrigen, String cuentaDestino) {
        super(idMovimiento, fechaHora, monto, cuentaOrigen);
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto de la transferencia debe ser positivo.");
        }
        this.cuentaDestino = Cuenta.validarNumero(cuentaDestino);
        if (this.cuentaDestino.equals(cuentaOrigen)) {
            throw new IllegalArgumentException("La cuenta destino debe ser distinta a la cuenta origen.");
        }
    }

    @Override
    public String getTipo() {
        return "Transferencia";
    }

    @Override
    public String getCuentaDestino() {
        return cuentaDestino;
    }

    @Override
    public String toString() {
        return "[" + idMovimiento + "] Transferencia | " + getFechaHoraTexto()
                + " | Origen: " + cuentaOrigen + " -> Destino: " + cuentaDestino
                + " | Monto: $" + String.format("%.2f", monto);
    }
}
