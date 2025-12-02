package com.example.greentrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.greentrack.entities.Defi;
import com.example.greentrack.entities.Participation;
import java.util.List;

public class DefisActivity extends AppCompatActivity {

    private LinearLayout layoutDefis;
    private DBHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_defis);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");

        initViews();
        loadDefis();
    }

    private void initViews() {
        layoutDefis = findViewById(R.id.layoutDefis);
    }

    private void loadDefis() {
        List<Defi> defis = dbHelper.getAllDefis();
        List<Participation> participations = dbHelper.getParticipationsByUser(currentUserId);

        if (defis.isEmpty()) {
            showEmptyMessage();
            return;
        }

        for (Defi defi : defis) {
            addDefiCard(defi, participations);
        }
    }

    private void addDefiCard(Defi defi, List<Participation> participations) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(ContextCompat.getDrawable(this, R.drawable.card_background));
        card.setPadding(32, 24, 32, 24);

        // Ajouter un ID à la carte pour référence
        card.setId(View.generateViewId());

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(16, 8, 16, 16);
        card.setLayoutParams(params);

        // Vérifier si l'utilisateur participe déjà
        boolean alreadyParticipating = false;
        int progression = 0;
        for (Participation p : participations) {
            if (p.getDefiId().equals(defi.getDefiId())) {
                alreadyParticipating = true;
                progression = p.getProgression();
                break;
            }
        }

        // Titre
        TextView textTitre = new TextView(this);
        textTitre.setText(defi.getTitre());
        textTitre.setTextSize(20);
        textTitre.setTextColor(0xFF2E7D32);
        textTitre.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(textTitre);

        // Description
        TextView textDesc = new TextView(this);
        textDesc.setText(defi.getDescription());
        textDesc.setTextSize(14);
        textDesc.setTextColor(0xFF666666);
        textDesc.setPadding(0, 8, 0, 8);
        card.addView(textDesc);

        // Récompense
        TextView textRecompense = new TextView(this);
        textRecompense.setText("🎯 " + defi.getPointsRecompense() + " points");
        textRecompense.setTextSize(14);
        textRecompense.setTextColor(0xFF4CAF50);
        textRecompense.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(textRecompense);

        // Statut
        TextView textStatut = new TextView(this);
        textStatut.setTextSize(14);
        textStatut.setPadding(0, 8, 0, 0);

        if (alreadyParticipating) {
            boolean estComplete = dbHelper.estDefiComplete(currentUserId, defi.getDefiId());
            int objectif = dbHelper.getObjectifDefi(defi.getDefiId());

            if (estComplete) {
                textStatut.setText("✅ Défi complété ! " + progression + "/" + objectif);
                textStatut.setTextColor(0xFF4CAF50);
            } else {
                textStatut.setText("🎯 En cours: " + progression + "/" + objectif);
                textStatut.setTextColor(0xFFFF9800);
            }
        } else {
            textStatut.setText("📌 Cliquez pour rejoindre le défi");
            textStatut.setTextColor(0xFF2196F3);
            textStatut.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        card.addView(textStatut);

        // Ajouter le clic sur la carte
        if (!alreadyParticipating) {
            card.setClickable(true);
            card.setOnClickListener(v -> rejoindreDefi(defi));
            card.setBackground(ContextCompat.getDrawable(this, R.drawable.card_clickable));
        } else {
            // Si déjà participant, montrer les détails
            card.setOnClickListener(v -> {
                Intent intent = new Intent(DefisActivity.this, DefiDetailActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                intent.putExtra("DEFI_ID", defi.getDefiId());
                startActivity(intent);
            });
        }

        layoutDefis.addView(card);
    }

    private void rejoindreDefi(Defi defi) {
        if (dbHelper.rejoindreDefi(currentUserId, defi.getDefiId())) {
            Toast.makeText(this, "✅ Défi rejoint: " + defi.getTitre(), Toast.LENGTH_SHORT).show();

            // Mettre à jour l'interface
            layoutDefis.removeAllViews();
            loadDefis();
        } else {
            Toast.makeText(this, "Erreur lors de la participation", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEmptyMessage() {
        TextView textView = new TextView(this);
        textView.setText("Aucun défi disponible pour le moment");
        textView.setTextSize(16);
        textView.setTextColor(0xFF666666);
        textView.setPadding(32, 32, 32, 32);
        textView.setGravity(android.view.Gravity.CENTER);
        layoutDefis.addView(textView);
    }
}