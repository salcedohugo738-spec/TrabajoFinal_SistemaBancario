/**Hugo Emmanuel Salcedo Alvarez
Juan Adrian Morales Escobar
**/

package back_end;

import java.time.LocalDateTime;

/** Consulta de saldo: no mueve dinero. */
public class Consulta extends Movimiento {

    public Consulta(String idMovimiento, LocalDateTime fechaHora, String cuentaOrigen) {
        super(idMovimiento, fechaHora, 0, cuentaOrigen);
    }

    @Override
    public String getTipo() {
        return "Consulta";
    }
}
