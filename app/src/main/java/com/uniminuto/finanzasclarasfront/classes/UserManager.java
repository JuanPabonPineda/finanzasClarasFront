package com.uniminuto.finanzasclarasfront.classes;

import android.content.Context;

import com.uniminuto.finanzasclarasfront.model.users.User;
import com.uniminuto.finanzasclarasfront.model.users.UserDAO;

public class UserManager {

    private static final int PIN_LENGTH = 4;
    private final UserDAO userDAO;

    public UserManager(Context context) {
        this.userDAO = new UserDAO(context.getApplicationContext());
    }

    /**
     * Registra un usuario. Devuelve null si salió bien, o el mensaje de error
     * @param name
     * @param pin
     * @param pinConfirmation
     * @return
     */
    public String registerUser(String name, String pin, String pinConfirmation) {
        String error = validate(name, pin, pinConfirmation);
        if (error != null) return error;

        User user = new User(name.trim(), PinHasher.hash(pin));
        long id = userDAO.insert(user);
        return (id == -1) ? "Ese nombre de usuario ya existe" : null;
    }

    /**
     * Verifica parametros para registro de usuario
     * @param name
     * @param pin
     * @param confirmation
     * @return
     */
    private String validate(String name, String pin, String confirmation) {
        if (name == null || name.trim().isEmpty()) {
            return "El nombre es obligatorio";
        }
        if (pin == null || !pin.matches("\\d{" + PIN_LENGTH + "}")) {
            return "El PIN debe tener " + PIN_LENGTH + " números";
        }
        if (confirmation == null || confirmation.isEmpty()) {
            return "La confirmación del PIN es obligatoria";
        }
        if (!pin.equals(confirmation)) {
            return "Los PIN no coinciden";
        }
        return null;
    }
}