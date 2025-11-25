package com.example.greentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Utilisateur;
import java.util.Date;

public class RegisterActivity extends AppCompatActivity {
    private EditText editTextNom, editTextPrenom, editTextEmail, editTextPassword;
    private Button buttonRegister;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DBHelper(this);
        initViews();
        setupListeners();
    }

    private void initViews() {
        editTextNom = findViewById(R.id.editTextNom);
        editTextPrenom = findViewById(R.id.editTextPrenom);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
    }

    private void setupListeners() {
        buttonRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String nom = editTextNom.getText().toString().trim();
        String prenom = editTextPrenom.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Validation des champs
        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation email simple
        if (!email.contains("@")) {
            Toast.makeText(this, "Format d'email invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation mot de passe
        if (password.length() < 3) {
            Toast.makeText(this, "Le mot de passe doit contenir au moins 3 caractères", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Vérifier si l'email existe déjà
            if (dbHelper.getUserByEmail(email) != null) {
                Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
                return;
            }

            // Créer l'ID utilisateur
            String userId = "USR_" + System.currentTimeMillis();

            // Créer l'utilisateur
            Utilisateur user = new Utilisateur(userId, nom, prenom, email, password, 0, "débutant", new Date());

            // Ajouter l'utilisateur
            if (dbHelper.addUser(user)) {
                Toast.makeText(this, "Compte créé avec succès! Vous pouvez maintenant vous connecter", Toast.LENGTH_LONG).show();

                // Redirection vers LoginActivity
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de la création du compte. Veuillez réessayer.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur inattendue: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}