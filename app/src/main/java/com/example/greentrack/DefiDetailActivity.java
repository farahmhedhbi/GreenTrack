package com.example.greentrack;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Defi;
import com.example.greentrack.entities.Participation;

public class DefiDetailActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private String currentUserId;
    private String defiId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_defi_detail);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");
        defiId = getIntent().getStringExtra("DEFI_ID");

        initViews();
        loadDefiDetails();
    }

    private void initViews() {
        // Récupérer les vues
        TextView textTitre = findViewById(R.id.textTitre);
        TextView textDescription = findViewById(R.id.textDescription);
        TextView textProgression = findViewById(R.id.textProgression);
        TextView textRecompense = findViewById(R.id.textRecompense);
        TextView textStatut = findViewById(R.id.textStatut);
    }

    private void loadDefiDetails() {
        Defi defi = dbHelper.getDefiById(defiId);
        Participation participation = dbHelper.getParticipation(currentUserId, defiId);

        if (defi != null) {
            TextView textTitre = findViewById(R.id.textTitre);
            TextView textDescription = findViewById(R.id.textDescription);
            TextView textRecompense = findViewById(R.id.textRecompense);

            textTitre.setText(defi.getTitre());
            textDescription.setText(defi.getDescription());
            textRecompense.setText("Récompense: " + defi.getPointsRecompense() + " points");

            if (participation != null) {
                int progression = participation.getProgression();
                int objectif = dbHelper.getObjectifDefi(defiId);
                boolean estComplete = dbHelper.estDefiComplete(currentUserId, defiId);

                TextView textProgression = findViewById(R.id.textProgression);
                TextView textStatut = findViewById(R.id.textStatut);

                textProgression.setText("Progression: " + progression + "/" + objectif);

                if (estComplete) {
                    textStatut.setText("✅ Défi complété !");
                    textStatut.setTextColor(0xFF4CAF50);
                } else {
                    textStatut.setText("🎯 Défi en cours");
                    textStatut.setTextColor(0xFFFF9800);
                }
            }
        }
    }
}