package com.example.forumapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.forumapp.MainActivity;
import com.example.forumapp.R;
import com.example.forumapp.models.User;
import com.example.forumapp.repository.ForumRepository;
import com.example.forumapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilDisplayName;
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private TextInputEditText etDisplayName;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialButton btnRegister;
    private ForumRepository repository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        repository = new ForumRepository(this);
        sessionManager = new SessionManager(this);

        tilDisplayName = findViewById(R.id.tilRegDisplayName);
        tilUsername = findViewById(R.id.tilRegUsername);
        tilPassword = findViewById(R.id.tilRegPassword);
        etDisplayName = findViewById(R.id.etRegDisplayName);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        tilDisplayName.setError(null);
        tilUsername.setError(null);
        tilPassword.setError(null);

        String displayName = etDisplayName.getText() != null ? etDisplayName.getText().toString().trim() : "";
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(displayName)) {
            tilDisplayName.setError(getString(R.string.error_empty_field));
            return;
        }
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError(getString(R.string.error_empty_field));
            return;
        }
        if (password.length() < 4) {
            tilPassword.setError(getString(R.string.error_short_password));
            return;
        }

        btnRegister.setEnabled(false);
        repository.registerUser(username, displayName, password, new ForumRepository.DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                btnRegister.setEnabled(true);
                sessionManager.createLoginSession(user);
                Toast.makeText(RegisterActivity.this, R.string.msg_register_success, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}