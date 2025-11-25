package com.example.greentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.greentrack.entities.Defi;
import com.example.greentrack.entities.Participation;
import java.util.List;

public class MesDefisActivity extends AppCompatActivity {

    private LinearLayout layoutMesDefis;
    private DBHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_defis);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");

        initViews();
        loadMesDefis();
    }

    private void initViews() {
        layoutMesDefis = findViewById(R.id.layoutMesDefis);
    }

    private void loadMesDefis() {
        List<Participation> participations = dbHelper.getParticipationsByUser(currentUserId);

        if (participations.isEmpty()) {
            showEmptyMessage();
            return;
        }

        for (Participation participation : participations) {
            Defi defi = dbHelper.getDefiById(participation.getDefiId());
            if (defi != null) {
                addDefiEnCoursCard(defi, participation);
            }
        }
    }

    private void addDefiEnCoursCard(Defi defi, Participation participation) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(ContextCompat.getDrawable(this, R.drawable.card_background));
        card.setPadding(32, 24, 32, 24);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(16, 8, 16, 16);
        card.setLayoutParams(params);

        boolean estComplete = dbHelper.estDefiComplete(currentUserId, defi.getDefiId());
        int objectif = dbHelper.getObjectifDefi(defi.getDefiId());

        // Titre avec statut
        TextView textTitre = new TextView(this);
        textTitre.setText(defi.getTitre() + (estComplete ? " ✅" : " 🎯"));
        textTitre.setTextSize(20);
        textTitre.setTextColor(estComplete ? 0xFF4CAF50 : 0xFF2E7D32);
        textTitre.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(textTitre);

        // Barre de progression
        TextView textProgression = new TextView(this);
        textProgression.setText("Progression: " + participation.getProgression() + "/" + objectif);
        textProgression.setTextSize(16);
        textProgression.setTextColor(0xFF666666);
        textProgression.setPadding(0, 8, 0, 8);
        card.addView(textProgression);

        // Description
        TextView textDesc = new TextView(this);
        textDesc.setText(defi.getDescription());
        textDesc.setTextSize(14);
        textDesc.setTextColor(0xFF666666);
        textDesc.setPadding(0, 4, 0, 8);
        card.addView(textDesc);

        // Récompense
        TextView textRecompense = new TextView(this);
        if (estComplete) {
            textRecompense.setText("🎁 Récompense obtenue: " + defi.getPointsRecompense() + " points");
            textRecompense.setTextColor(0xFF4CAF50);
        } else {
            textRecompense.setText("🎯 Récompense: " + defi.getPointsRecompense() + " points");
            textRecompense.setTextColor(0xFFFF9800);
        }
        textRecompense.setTextSize(14);
        textRecompense.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(textRecompense);

        layoutMesDefis.addView(card);
    }

    private void showEmptyMessage() {
        TextView textView = new TextView(this);
        textView.setText("Vous ne participez à aucun défi pour le moment\n\n" +
                "Rejoignez un défi pour commencer votre aventure !");
        textView.setTextSize(16);
        textView.setTextColor(0xFF666666);
        textView.setPadding(32, 32, 32, 32);
        textView.setGravity(android.view.Gravity.CENTER);
        textView.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
        layoutMesDefis.addView(textView);
    }
}