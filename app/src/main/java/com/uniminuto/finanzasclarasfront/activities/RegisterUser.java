package com.uniminuto.finanzasclarasfront.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.classes.UserManager;

public class RegisterUser extends AppCompatActivity {

    private UserManager userManager;
    private EditText nameInput, pinInput, pinConfirmInput;
    private MaterialButton loginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.registerScroll), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        initObjects();
        initListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Habilitar el botón de inicio de sesión
        loginLink.setEnabled(userManager.hasAnyUser());
    }

    private void initObjects() {
        nameInput = findViewById(R.id.nameInput);
        pinInput = findViewById(R.id.pinInput);
        pinConfirmInput = findViewById(R.id.pinConfirmInput);
        userManager = new UserManager(this);
        loginLink = findViewById(R.id.loginLink);
        loginLink.setEnabled(userManager.hasAnyUser());
    }

    private void initListeners() {
        findViewById(R.id.createButton).setOnClickListener(v -> submit());
        pinConfirmInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            submit();
            return true;
        });
        findViewById(R.id.loginLink).setOnClickListener(v -> nextView());
    }

    private void submit() {
        String error = userManager.registerUser(
                nameInput.getText().toString(),
                pinInput.getText().toString(),
                pinConfirmInput.getText().toString());

        if (error != null) {
            toast(error);
            return;
        }
        toast("Usuario registrado");
        pinInput.setText("");
        pinConfirmInput.setText("");
        nextView();
    }

    private void nextView() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}