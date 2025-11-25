package com.example.greentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView textViewStatsUsers, textViewStatsActions, textViewStatsCo2;
    private Button buttonManageCategories, buttonManageDefis, buttonViewUsers, buttonViewActions, buttonLogout;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        try {
            dbHelper = new DBHelper(this);

            initViews();
            loadStatistics();
            setupListeners();

            Toast.makeText(this, "Panel Admin - Bienvenue!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement du panel admin", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            finish();
        }
    }

    private void initViews() {
        try {
            buttonManageCategories = findViewById(R.id.buttonManageCategories);
            buttonManageDefis = findViewById(R.id.buttonManageDefis);
            buttonViewUsers = findViewById(R.id.buttonViewUsers);
            buttonViewActions = findViewById(R.id.buttonViewActions);
            buttonLogout = findViewById(R.id.buttonLogout);
        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation des vues", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void loadStatistics() {
        try {
            if (dbHelper != null) {
                int totalUsers = dbHelper.getTotalUsers();
                int totalActions = dbHelper.getTotalActions();
                double totalCo2 = dbHelper.getTotalCo2Saved();

                if (textViewStatsUsers != null) {
                    textViewStatsUsers.setText(totalUsers + " utilisateurs");
                }
                if (textViewStatsActions != null) {
                    textViewStatsActions.setText(totalActions + " actions");
                }
                if (textViewStatsCo2 != null) {
                    textViewStatsCo2.setText(String.format("%.1f kg CO2", totalCo2));
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement des statistiques", Toast.LENGTH_SHORT).show();
            e.printStackTrace();

            // Valeurs par défaut en cas d'erreur
            if (textViewStatsUsers != null) textViewStatsUsers.setText("0 utilisateurs");
            if (textViewStatsActions != null) textViewStatsActions.setText("0 actions");
            if (textViewStatsCo2 != null) textViewStatsCo2.setText("0.0 kg CO2");
        }
    }

    private void setupListeners() {
        try {
            buttonManageCategories.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, ManageCategoriesActivity.class);
                startActivity(intent);
            });

            buttonManageDefis.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, ManageDefisActivity.class);
                startActivity(intent);
            });

            buttonViewUsers.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, ViewUsersActivity.class);
                startActivity(intent);
            });

            buttonViewActions.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, ViewActionsActivity.class);
                startActivity(intent);
            });

            buttonLogout.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            });
        } catch (Exception e) {
            Toast.makeText(this, "Erreur de configuration des boutons", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            loadStatistics();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}