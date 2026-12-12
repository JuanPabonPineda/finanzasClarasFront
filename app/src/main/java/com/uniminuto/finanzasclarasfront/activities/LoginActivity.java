package com.uniminuto.finanzasclarasfront.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.activities.MainActivity;
import com.uniminuto.finanzasclarasfront.classes.LoginAttemptLimiter;
import com.uniminuto.finanzasclarasfront.classes.UserManager;

public class LoginActivity extends AppCompatActivity {

    private EditText nameInput, pinInput;
    private MaterialButton loginButton, createUserLink;
    private TextView pinError;

    private UserManager userManager;
    private LoginAttemptLimiter limiter;
    private CountDownTimer lockTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.pinLoginScroll),
                (v, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                }
        );

        initObjects();
        initListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (limiter.isLocked()) {
            startLockCountdown();
        }

        createUserLink.setEnabled(!userManager.hasAnyUser());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (lockTimer != null) {
            lockTimer.cancel();
        }
    }

    private void initObjects() {
        userManager = new UserManager(this);
        limiter = new LoginAttemptLimiter(this);

        nameInput = findViewById(R.id.nameLoginInput);
        pinInput = findViewById(R.id.pinLoginInput);
        loginButton = findViewById(R.id.loginButton);
        pinError = findViewById(R.id.pinError);
        createUserLink = findViewById(R.id.createUserLink);

        createUserLink.setEnabled(!userManager.hasAnyUser());
    }

    private void initListeners() {
        loginButton.setOnClickListener(v -> submit());
        createUserLink.setOnClickListener(v -> registerUser());
    }

    private void submit() {
        if (limiter.isLocked()) {
            startLockCountdown();
            return;
        }

        String error = userManager.login(
                nameInput.getText().toString(),
                pinInput.getText().toString()
        );

        if (error == null) {
            limiter.reset();
            toast("Inicio de sesión exitoso");
            nextView();
            return;
        }

        pinInput.setText("");

        if (limiter.registerFailure()) {
            startLockCountdown();
        } else {
            showError(
                    error + ". Te quedan "
                            + limiter.getRemainingAttempts()
                            + " intentos."
            );
        }
    }

    private void startLockCountdown() {
        setLocked(true);

        if (lockTimer != null) {
            lockTimer.cancel();
        }

        lockTimer = new CountDownTimer(
                limiter.getRemainingMs(), 1000
        ) {
            @Override
            public void onTick(long msLeft) {
                long seconds = (msLeft + 999) / 1000;
                showError(
                        "Demasiados intentos. Intenta de nuevo en "
                                + seconds + " s."
                );
            }

            @Override
            public void onFinish() {
                pinError.setVisibility(View.INVISIBLE);
                setLocked(false);
                pinInput.requestFocus();
            }
        }.start();
    }

    private void setLocked(boolean locked) {
        nameInput.setEnabled(!locked);
        pinInput.setEnabled(!locked);
        loginButton.setEnabled(!locked);
    }

    private void showError(String msg) {
        pinError.setText(msg);
        pinError.setVisibility(View.VISIBLE);
    }

    private void nextView() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void registerUser() {
        startActivity(new Intent(this, RegisterUser.class));
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
