/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import java.time.LocalDateTime;

/** Retiro de una cuenta: resta el monto al saldo. */
public class Retiro extends Movimiento {

    public Retiro(String idMovimiento, LocalDateTime fechaHora, double monto, String cuentaOrigen) {
        super(idMovimiento, fechaHora, monto, cuentaOrigen);
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto del retiro debe ser positivo.");
        }
    }

    @Override
    public String getTipo() {
        return "Retiro";
    }
}
