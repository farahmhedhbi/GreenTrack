package com.example.greentrack;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Utilisateur;

public class StatsActivity extends AppCompatActivity {

    private TextView textViewTotalPoints, textViewNiveau, textViewTotalCo2;
    private LinearLayout layoutWeeklyStats;
    private DBHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");

        initViews();
        loadUserStats();
        loadWeeklyStats();
    }

    private void initViews() {
        textViewTotalPoints = findViewById(R.id.textViewTotalPoints);
        textViewNiveau = findViewById(R.id.textViewNiveau);
        textViewTotalCo2 = findViewById(R.id.textViewTotalCo2);
        layoutWeeklyStats = findViewById(R.id.layoutWeeklyStats);
    }

    private void loadUserStats() {
        Utilisateur user = dbHelper.getUserById(currentUserId);
        if (user != null) {
            textViewTotalPoints.setText(user.getScoreTotal() + " points");
            textViewNiveau.setText(user.getNiveau());

            double totalCo2 = dbHelper.getTotalCo2Economise(currentUserId);
            textViewTotalCo2.setText(String.format("%.1f kg CO2", totalCo2));
        }
    }

    private void loadWeeklyStats() {
        // Statistiques hebdomadaires simulées (d'après le scénario)
        addStatItem("Lundi", "45 pts", "(vélo + repas végétarien)");
        addStatItem("Mardi", "38 pts", "(transport commun + recyclage)");
        addStatItem("Mercredi", "62 pts", "(vélo x2 + repas local)");
        addStatItem("Jeudi", "58 pts", "(compostage + économie d'énergie)");
        addStatItem("Vendredi", "63 pts", "(vélo + repas végétarien + compost)");

        // Prochain objectif
        addNextGoal();
    }

    private void addStatItem(String jour, String points, String details) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.HORIZONTAL);
        itemLayout.setPadding(0, 12, 0, 12);

        TextView textJour = new TextView(this);
        textJour.setText(jour);
        textJour.setWidth(200);
        textJour.setTextSize(16);
        textJour.setTextColor(0xFF2E7D32);

        TextView textPoints = new TextView(this);
        textPoints.setText(points);
        textPoints.setWidth(120);
        textPoints.setTextSize(16);
        textPoints.setTextColor(0xFF4CAF50);
        textPoints.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView textDetails = new TextView(this);
        textDetails.setText(details);
        textDetails.setTextSize(14);
        textDetails.setTextColor(0xFF666666);

        itemLayout.addView(textJour);
        itemLayout.addView(textPoints);
        itemLayout.addView(textDetails);

        layoutWeeklyStats.addView(itemLayout);
    }

    private void addNextGoal() {
        TextView textGoal = new TextView(this);
        textGoal.setText("\n🎯 Prochain Objectif: Eco-warrior (32 points restants)");
        textGoal.setTextSize(16);
        textGoal.setTextColor(0xFFFF9800);
        textGoal.setTypeface(null, android.graphics.Typeface.BOLD);
        textGoal.setPadding(0, 20, 0, 0);

        layoutWeeklyStats.addView(textGoal);
    }
}