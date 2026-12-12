# finanzasClarasFront
android de finanzas claras

## HU-03 Gestionar cuentas (EP02)
Como usuario, quiero crear, editar y desactivar mis cuentas, para ver el saldo de cada una.

- Pantalla `AccountsActivity` (se abre con **Ver cuentas** en el inicio).
- Tipos: Efectivo, Cuenta bancaria y Tarjeta de crédito.
- Al tocar una cuenta: **Editar**, **Desactivar / Activar** y **Eliminar** (solo si no tiene movimientos; si tiene, se ofrece desactivarla).
- Saldo de cada cuenta = saldo inicial + ingresos − gastos (tabla `movimientos`). En tarjetas se muestra la deuda = deuda inicial + gastos − pagos.
- Tabla nueva `accounts (id_acc, acc_name, acc_type, initial_balance, active, created_at)` en `ManageDB` versión 2. La migración no borra los usuarios.
