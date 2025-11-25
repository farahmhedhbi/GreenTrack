package com.example.greentrack;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Utilisateur;
import java.util.List;

public class ViewUsersActivity extends AppCompatActivity {

    private LinearLayout layoutUsers;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_users);

        try {
            dbHelper = new DBHelper(this);
            initViews();
            loadUsers();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement des utilisateurs", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            finish();
        }
    }

    private void initViews() {
        try {
            layoutUsers = findViewById(R.id.layoutUsers);
        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation des vues", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void loadUsers() {
        try {
            layoutUsers.removeAllViews();
            List<Utilisateur> users = dbHelper.getAllUsers();

            if (users == null || users.isEmpty()) {
                TextView textView = new TextView(this);
                textView.setText("Aucun utilisateur inscrit");
                textView.setTextSize(16);
                textView.setTextColor(0xFF666666);
                textView.setPadding(32, 32, 32, 32);
                textView.setGravity(Gravity.CENTER);
                layoutUsers.addView(textView);
                return;
            }

            for (Utilisateur user : users) {
                if (user != null) {
                    addUserCard(user);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du chargement des utilisateurs", Toast.LENGTH_SHORT).show();
            e.printStackTrace();

            // Afficher un message d'erreur
            TextView errorView = new TextView(this);
            errorView.setText("Erreur de chargement des données");
            errorView.setTextSize(16);
            errorView.setTextColor(0xFFD32F2F);
            errorView.setPadding(32, 32, 32, 32);
            errorView.setGravity(Gravity.CENTER);
            layoutUsers.addView(errorView);
        }
    }

    private void addUserCard(Utilisateur user) {
        try {
            View cardView = getLayoutInflater().inflate(R.layout.item_user, null);

            TextView textNom = cardView.findViewById(R.id.textNom);
            TextView textEmail = cardView.findViewById(R.id.textEmail);
            TextView textScore = cardView.findViewById(R.id.textScore);
            TextView textNiveau = cardView.findViewById(R.id.textNiveau);
            TextView textCo2 = cardView.findViewById(R.id.textCo2);

            // Vérifier que tous les TextViews existent
            if (textNom != null && textEmail != null && textScore != null &&
                    textNiveau != null && textCo2 != null) {

                textNom.setText(user.getPrenom() + " " + user.getNom());
                textEmail.setText(user.getEmail());
                textScore.setText("Score: " + user.getScoreTotal() + " points");
                textNiveau.setText("Niveau: " + user.getNiveau());

                // Calculer le CO2 économisé
                double co2Economise = dbHelper.getTotalCo2Economise(user.getUserId());
                textCo2.setText(String.format("CO2 économisé: %.1f kg", co2Economise));

                layoutUsers.addView(cardView);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Ignorer cette carte et continuer avec les suivantes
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