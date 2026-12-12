# finanzasClarasFront
android de finanzas claras

## HU-03 Gestionar cuentas (EP02)
Como usuario, quiero crear, editar y desactivar mis cuentas, para ver el saldo de cada una.

- Pantalla `AccountsActivity` (se abre con **Ver cuentas** en el inicio).
- Tipos: Efectivo, Cuenta bancaria y Tarjeta de crédito.
- Al tocar una cuenta: **Editar**, **Desactivar / Activar** y **Eliminar** (solo si no tiene movimientos; si tiene, se ofrece desactivarla).
- Saldo de cada cuenta = saldo inicial + ingresos − gastos (tabla `movimientos`). En tarjetas se muestra la deuda = deuda inicial + gastos − pagos.
- Tabla nueva `accounts (id_acc, acc_name, acc_type, initial_balance, active, created_at)` en `ManageDB` versión 2. La migración no borra los usuarios.

## HU-04 Gestionar categorías (EP02)
Como usuario, quiero crear y editar categorías de ingresos y gastos, para clasificar mis movimientos a mi manera.

- Pantalla `CategoriesActivity` (se abre tocando la tarjeta **Gastos por categoría** del inicio).
- Selector **Gastos / Ingresos**, botón **Nueva categoría**.
- Al tocar una categoría: **Editar** y **Eliminar** (solo si ningún movimiento la usa).
- Nombre obligatorio, de 2 a 30 caracteres y sin repetir dentro del mismo tipo.
- Si se cambia el nombre, también se actualiza en los movimientos ya registrados.
- Tabla nueva `categories (id_cat, cat_name, cat_type)` en `ManageDB` versión 3, con categorías por defecto.
