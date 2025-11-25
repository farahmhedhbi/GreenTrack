package com.example.greentrack;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Defi;
import java.util.Date;
import java.util.List;

public class ManageDefisActivity extends AppCompatActivity {

    private LinearLayout layoutDefis;
    private EditText editTextTitre, editTextDescription, editTextPoints;
    private Button buttonAjouter;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_defis);

        dbHelper = new DBHelper(this);
        initViews();
        loadDefis();
        setupListeners();
    }

    private void initViews() {
        layoutDefis = findViewById(R.id.layoutDefis);
        editTextTitre = findViewById(R.id.editTextTitre);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPoints = findViewById(R.id.editTextPoints);
        buttonAjouter = findViewById(R.id.buttonAjouter);
    }

    private void loadDefis() {
        layoutDefis.removeAllViews();
        List<Defi> defis = dbHelper.getAllDefis();

        if (defis.isEmpty()) {
            TextView textView = new TextView(this);
            textView.setText("Aucun défi disponible");
            textView.setTextSize(16);
            textView.setTextColor(0xFF666666);
            textView.setPadding(32, 32, 32, 32);
            textView.setGravity(Gravity.CENTER);
            layoutDefis.addView(textView);
            return;
        }

        for (Defi defi : defis) {
            addDefiCard(defi);
        }
    }

    private void addDefiCard(Defi defi) {
        View cardView = getLayoutInflater().inflate(R.layout.item_defi_admin, null);

        TextView textTitre = cardView.findViewById(R.id.textTitre);
        TextView textDescription = cardView.findViewById(R.id.textDescription);
        TextView textPoints = cardView.findViewById(R.id.textPoints);
        TextView textStatut = cardView.findViewById(R.id.textStatut);
        ImageButton buttonEdit = cardView.findViewById(R.id.buttonEdit); // Changé en ImageButton
        ImageButton buttonDelete = cardView.findViewById(R.id.buttonDelete); // Changé en ImageButton

        textTitre.setText(defi.getTitre());
        textDescription.setText(defi.getDescription());
        textPoints.setText("Récompense: " + defi.getPointsRecompense() + " points");
        textStatut.setText("Statut: " + defi.getStatut());

        buttonEdit.setOnClickListener(v -> showEditDialog(defi));
        buttonDelete.setOnClickListener(v -> deleteDefi(defi));

        layoutDefis.addView(cardView);
    }

    private void setupListeners() {
        buttonAjouter.setOnClickListener(v -> ajouterDefi());
    }

    private void ajouterDefi() {
        String titre = editTextTitre.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String pointsText = editTextPoints.getText().toString().trim();

        if (titre.isEmpty() || description.isEmpty() || pointsText.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int points = Integer.parseInt(pointsText);

            String defiId = "DEFI_" + System.currentTimeMillis();
            Defi defi = new Defi(defiId, titre, description, new Date(),
                    new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000),
                    points, "actif");

            if (dbHelper.addDefi(defi)) {
                Toast.makeText(this, "Défi ajouté avec succès!", Toast.LENGTH_SHORT).show();
                clearForm();
                loadDefis();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Points invalides", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditDialog(Defi defi) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Modifier le défi");

        // Création programmatique du dialog pour éviter les erreurs de layout
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(50, 30, 50, 30);

        // Champ titre
        EditText editTitre = new EditText(this);
        editTitre.setHint("Titre du défi");
        editTitre.setText(defi.getTitre());
        editTitre.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        editTitre.setPadding(20, 20, 20, 20);
        editTitre.setBackgroundResource(R.drawable.edittext_background);
        dialogLayout.addView(editTitre);

        // Champ description
        EditText editDescription = new EditText(this);
        editDescription.setHint("Description du défi");
        editDescription.setText(defi.getDescription());
        editDescription.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        editDescription.setPadding(20, 20, 20, 20);
        editDescription.setBackgroundResource(R.drawable.edittext_background);
        dialogLayout.addView(editDescription);

        // Champ points
        EditText editPoints = new EditText(this);
        editPoints.setHint("Points de récompense");
        editPoints.setText(String.valueOf(defi.getPointsRecompense()));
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
            String nouveauTitre = editTitre.getText().toString().trim();
            String nouvelleDescription = editDescription.getText().toString().trim();
            String nouveauxPointsText = editPoints.getText().toString().trim();

            if (nouveauTitre.isEmpty() || nouvelleDescription.isEmpty() || nouveauxPointsText.isEmpty()) {
                Toast.makeText(this, "Tous les champs sont requis", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int nouveauxPoints = Integer.parseInt(nouveauxPointsText);

                if (dbHelper.updateDefi(defi.getDefiId(), nouveauTitre, nouvelleDescription, nouveauxPoints)) {
                    Toast.makeText(this, "Défi modifié avec succès!", Toast.LENGTH_SHORT).show();
                    loadDefis();
                } else {
                    Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Points invalides", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void deleteDefi(Defi defi) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Êtes-vous sûr de vouloir supprimer le défi \"" + defi.getTitre() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    if (dbHelper.deleteDefi(defi.getDefiId())) {
                        Toast.makeText(this, "Défi supprimé avec succès!", Toast.LENGTH_SHORT).show();
                        loadDefis();
                    } else {
                        Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void clearForm() {
        editTextTitre.setText("");
        editTextDescription.setText("");
        editTextPoints.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}