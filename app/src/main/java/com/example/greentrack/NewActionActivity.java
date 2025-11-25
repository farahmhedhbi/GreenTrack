package com.example.greentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Action;
import com.example.greentrack.entities.Categorie;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NewActionActivity extends AppCompatActivity {

    private Spinner spinnerCategorie, spinnerTypeAction;
    private EditText editTextQuantite;
    private Button buttonEnregistrer;
    private DBHelper dbHelper;
    private String currentUserId;
    private List<Categorie> categoriesList; // Garder une référence à la liste

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_action);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");

        initViews();
        loadCategories();
        setupListeners();
    }

    private void initViews() {
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        spinnerTypeAction = findViewById(R.id.spinnerTypeAction);
        editTextQuantite = findViewById(R.id.editTextQuantite);
        buttonEnregistrer = findViewById(R.id.buttonEnregistrer);

        // Adapter pour les types d'actions
        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.types_actions,
                android.R.layout.simple_spinner_item
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTypeAction.setAdapter(typeAdapter);
    }

    private void loadCategories() {
        categoriesList = dbHelper.getAllCategories();

        if (categoriesList == null || categoriesList.isEmpty()) {
            Toast.makeText(this, "Aucune catégorie disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        // Créer une liste des noms de catégories pour l'affichage
        List<String> nomsCategories = new ArrayList<>();
        for (Categorie categorie : categoriesList) {
            nomsCategories.add(categorie.getNomCategorie()); // Utiliser getNom() ou la méthode appropriée
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomsCategories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(adapter);
    }

    private void setupListeners() {
        buttonEnregistrer.setOnClickListener(v -> enregistrerAction());
    }

    private void enregistrerAction() {
        int selectedPosition = spinnerCategorie.getSelectedItemPosition();

        if (selectedPosition == -1) {
            Toast.makeText(this, "Veuillez sélectionner une catégorie", Toast.LENGTH_SHORT).show();
            return;
        }

        Categorie categorie = categoriesList.get(selectedPosition);
        String typeAction = spinnerTypeAction.getSelectedItem().toString();
        String quantiteText = editTextQuantite.getText().toString().trim();

        if (quantiteText.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double quantite = Double.parseDouble(quantiteText);
            int pointsGagnes = (int) (quantite * categorie.getPointsParUnite());

            String actionId = "ACT_" + System.currentTimeMillis();
            Action action = new Action(actionId, currentUserId, categorie.getCategorieId(),
                    typeAction, quantite, new Date(), pointsGagnes);

            if (dbHelper.addAction(action)) {
                // Mettre à jour la progression des défis
                boolean progressionMiseAJour = dbHelper.incrementerProgressionDefi(currentUserId, typeAction);

                String message = "Action enregistrée! +" + pointsGagnes + " points\n" +
                        "CO2 économisé: " + (quantite * categorie.getPoidsCo2()) + " kg";

                if (progressionMiseAJour) {
                    message += "\n🎯 Progression d'un défi mise à jour !";
                }

                Toast.makeText(this, message, Toast.LENGTH_LONG).show();

                Intent returnIntent = new Intent();
                setResult(RESULT_OK, returnIntent);
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Quantité invalide", Toast.LENGTH_SHORT).show();
        }
    }
}