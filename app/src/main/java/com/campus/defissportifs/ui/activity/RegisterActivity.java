package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.UserDao;
import com.campus.defissportifs.databinding.ActivityRegisterBinding;
import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.model.User;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.ValidationUtils;


public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userDao = new UserDao(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        ArrayAdapter<CharSequence> roleAdapter = ArrayAdapter.createFromResource(
                this, R.array.roles_labels, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRole.setAdapter(roleAdapter);

        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.btnBackLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String lastName = textOf(binding.etLastName);
        String firstName = textOf(binding.etFirstName);
        String email = textOf(binding.etEmail);
        String institution = textOf(binding.etInstitution);
        String major = textOf(binding.etMajor);
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String confirm = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        binding.tilLastName.setError(null);
        binding.tilFirstName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilInstitution.setError(null);
        binding.tilMajor.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        boolean valid = true;
        if (!ValidationUtils.isNotBlank(lastName)) {
            binding.tilLastName.setError("Nom requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(firstName)) {
            binding.tilFirstName.setError("Prénom requis");
            valid = false;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("E-mail invalide");
            valid = false;
        } else if (userDao.isEmailRegistered(email)) {
            binding.tilEmail.setError("Cet e-mail est déjà utilisé");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(institution)) {
            binding.tilInstitution.setError("Établissement requis");
            valid = false;
        }
        if (!ValidationUtils.isNotBlank(major)) {
            binding.tilMajor.setError("Filière requise");
            valid = false;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError("Au moins 6 caractères");
            valid = false;
        }
        if (!password.equals(confirm)) {
            binding.tilConfirmPassword.setError("Les mots de passe ne correspondent pas");
            valid = false;
        }
        if (!valid) return;

        Role selectedRole = Role.fromCode(binding.spinnerRole.getSelectedItem().toString());
        User user = new User();
        user.setLastName(lastName);
        user.setFirstName(firstName);
        user.setEmail(email);
        user.setInstitution(institution);
        user.setMajor(major);
        user.setRole(selectedRole);

        long id = userDao.register(user, password);
        if (id > 0) {
            Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra(Constants.EXTRA_EMAIL, email);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de la création du compte.", Toast.LENGTH_SHORT).show();
        }
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
