package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.UserDao;
import com.campus.defissportifs.databinding.ActivityLoginBinding;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.SessionManager;
import com.campus.defissportifs.util.ValidationUtils;


public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private UserDao userDao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        userDao = new UserDao(this);

        // Si une session active et valide existe déjà, rediriger vers l'accueil
        if (sessionManager.isLoggedIn()) {
            User existing = userDao.getById(sessionManager.getUserId());
            if (existing != null && !existing.isSuspended()) {
                navigateToHome(existing);
                return;
            }
            sessionManager.clearSession();
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Pré-remplissage depuis RegisterActivity
        String prefilledEmail = getIntent().getStringExtra(Constants.EXTRA_EMAIL);
        if (prefilledEmail != null && !prefilledEmail.isEmpty()) {
            binding.etEmail.setText(prefilledEmail);
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        boolean valid = true;
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Adresse e-mail invalide");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(password)) {
            binding.tilPassword.setError("Mot de passe requis");
            valid = false;
        }
        if (!valid) return;

        User user = userDao.authenticate(email, password);
        if (user == null) {
            Toast.makeText(this, "E-mail ou mot de passe incorrect.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (user.isSuspended()) {
            Toast.makeText(this, R.string.error_account_suspended, Toast.LENGTH_LONG).show();
            return;
        }

        sessionManager.saveSession(user);
        navigateToHome(user);
    }

    private void navigateToHome(User user) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(Constants.EXTRA_USER_ID, user.getId());
        intent.putExtra(Constants.EXTRA_USER_ROLE, user.getRole().getCode());
        startActivity(intent);
        finish();
    }
}
