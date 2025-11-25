package com.example.greentrack;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Categorie;
import java.util.List;

public class ManageCategoriesActivity extends AppCompatActivity {

    private LinearLayout layoutCategories;
    private EditText editTextNom, editTextPoidsCo2, editTextPoints;
    private Button buttonAjouter;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_categories);

        dbHelper = new DBHelper(this);
        initViews();
        loadCategories();
        setupListeners();
    }

    private void initViews() {
        layoutCategories = findViewById(R.id.layoutCategories);
        editTextNom = findViewById(R.id.editTextNom);
        editTextPoidsCo2 = findViewById(R.id.editTextPoidsCo2);
        editTextPoints = findViewById(R.id.editTextPoints);
        buttonAjouter = findViewById(R.id.buttonAjouter);
    }

    private void loadCategories() {
        layoutCategories.removeAllViews();
        List<Categorie> categories = dbHelper.getAllCategories();

        if (categories.isEmpty()) {
            TextView textView = new TextView(this);
            textView.setText("Aucune catégorie disponible");
            textView.setTextSize(16);
            textView.setTextColor(0xFF666666);
            textView.setPadding(32, 32, 32, 32);
            textView.setGravity(Gravity.CENTER);
            layoutCategories.addView(textView);
            return;
        }

        for (Categorie categorie : categories) {
            addCategoryCard(categorie);
        }
    }

    private void addCategoryCard(Categorie categorie) {
        View cardView = getLayoutInflater().inflate(R.layout.item_category, null);

        TextView textNom = cardView.findViewById(R.id.textNom);
        TextView textPoidsCo2 = cardView.findViewById(R.id.textPoidsCo2);
        TextView textPoints = cardView.findViewById(R.id.textPoints);
        Button buttonEdit = cardView.findViewById(R.id.buttonEdit);
        Button buttonDelete = cardView.findViewById(R.id.buttonDelete);

        textNom.setText(categorie.getNomCategorie());
        textPoidsCo2.setText("CO2: " + categorie.getPoidsCo2() + " kg/unité");
        textPoints.setText("Points: " + categorie.getPointsParUnite() + "/unité");

        buttonEdit.setOnClickListener(v -> showEditDialog(categorie));
        buttonDelete.setOnClickListener(v -> deleteCategory(categorie));

        layoutCategories.addView(cardView);
    }

    private void setupListeners() {
        buttonAjouter.setOnClickListener(v -> ajouterCategorie());
    }

    private void ajouterCategorie() {
        String nom = editTextNom.getText().toString().trim();
        String poidsCo2Text = editTextPoidsCo2.getText().toString().trim();
        String pointsText = editTextPoints.getText().toString().trim();

        if (nom.isEmpty() || poidsCo2Text.isEmpty() || pointsText.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double poidsCo2 = Double.parseDouble(poidsCo2Text);
            int points = Integer.parseInt(pointsText);

            String categorieId = "CAT_" + System.currentTimeMillis();
            Categorie categorie = new Categorie(categorieId, nom, poidsCo2, points);

            if (dbHelper.addCategory(categorie)) {
                Toast.makeText(this, "Catégorie ajoutée avec succès!", Toast.LENGTH_SHORT).show();
                clearForm();
                loadCategories();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valeurs numériques invalides", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditDialog(Categorie categorie) {
        // Créer un dialog d'édition personnalisé
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Modifier la catégorie");

        // Créer la vue du dialog programmatiquement
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(50, 30, 50, 30);

        // Champ nom
        EditText editNom = new EditText(this);
        editNom.setHint("Nom de la catégorie");
        editNom.setText(categorie.getNomCategorie());
        editNom.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        editNom.setPadding(20, 20, 20, 20);
        editNom.setBackgroundResource(R.drawable.edittext_background);
        dialogLayout.addView(editNom);

        // Champ poids CO2
        EditText editPoidsCo2 = new EditText(this);
        editPoidsCo2.setHint("Poids CO2 (kg/unité)");
        editPoidsCo2.setText(String.valueOf(categorie.getPoidsCo2()));
        editPoidsCo2.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        editPoidsCo2.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        editPoidsCo2.setPadding(20, 20, 20, 20);
        editPoidsCo2.setBackgroundResource(R.drawable.edittext_background);
        dialogLayout.addView(editPoidsCo2);

        // Champ points
        EditText editPoints = new EditText(this);
        editPoints.setHint("Points par unité");
        editPoints.setText(String.valueOf(categorie.getPointsParUnite()));
        editPoints.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        editPoints.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        editPoints.setPadding(20, 20, 20, 20);
        editPoints.setBackgroundResource(R.drawable.edittext_background);
        dialogLayout.addView(editPoints);

        builder.setView(dialogLayout);
        builder.setPositiveButton("Sauvegarder", (dialog, which) -> {
            String nouveauNom = editNom.getText().toString().trim();
            String nouveauPoidsCo2Text = editPoidsCo2.getText().toString().trim();
            String nouveauPointsText = editPoints.getText().toString().trim();

            if (nouveauNom.isEmpty() || nouveauPoidsCo2Text.isEmpty() || nouveauPointsText.isEmpty()) {
                Toast.makeText(this, "Tous les champs sont requis", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double nouveauPoidsCo2 = Double.parseDouble(nouveauPoidsCo2Text);
                int nouveauPoints = Integer.parseInt(nouveauPointsText);

                if (dbHelper.updateCategory(categorie.getCategorieId(), nouveauNom, nouveauPoidsCo2, nouveauPoints)) {
                    Toast.makeText(this, "Catégorie modifiée avec succès!", Toast.LENGTH_SHORT).show();
                    loadCategories();
                } else {
                    Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Valeurs numériques invalides", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void deleteCategory(Categorie categorie) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Êtes-vous sûr de vouloir supprimer la catégorie \"" + categorie.getNomCategorie() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    if (dbHelper.deleteCategory(categorie.getCategorieId())) {
                        Toast.makeText(this, "Catégorie supprimée avec succès!", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void clearForm() {
        editTextNom.setText("");
        editTextPoidsCo2.setText("");
        editTextPoints.setText("");
    }
}