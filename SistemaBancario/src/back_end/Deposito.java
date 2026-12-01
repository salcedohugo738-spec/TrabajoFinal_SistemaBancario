/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import java.time.LocalDateTime;

/** Deposito a una cuenta: suma el monto al saldo. */
public class Deposito extends Movimiento {

    public Deposito(String idMovimiento, LocalDateTime fechaHora, double monto, String cuentaOrigen) {
        super(idMovimiento, fechaHora, monto, cuentaOrigen);
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto del deposito debe ser positivo.");
        }
    }

    @Override
    public String getTipo() {
        return "Deposito";
    }
}
