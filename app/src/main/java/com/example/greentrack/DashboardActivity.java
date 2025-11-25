package com.example.greentrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Utilisateur;

public class DashboardActivity extends AppCompatActivity {

    private TextView textViewWelcome, textViewPoints, textViewNiveau, textViewCo2;
    private Button buttonNewAction, buttonDefis, buttonStats, buttonHistory,buttonMesDefis, buttonLogout;
    private DBHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");

        initViews();
        loadUserData();
        setupListeners();

        Toast.makeText(this, "Bienvenue sur GreenTrack !", Toast.LENGTH_SHORT).show();
    }

    private void initViews() {
        textViewWelcome = findViewById(R.id.textViewWelcome);
        textViewPoints = findViewById(R.id.textViewPoints);
        textViewNiveau = findViewById(R.id.textViewNiveau);
        textViewCo2 = findViewById(R.id.textViewCo2);

        buttonNewAction = findViewById(R.id.buttonNewAction);
        buttonDefis = findViewById(R.id.buttonDefis);
        buttonStats = findViewById(R.id.buttonStats);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonLogout = findViewById(R.id.buttonLogout);
        buttonMesDefis = findViewById(R.id.buttonMesDefis);
    }

    private void loadUserData() {
        if (currentUserId != null) {
            Utilisateur user = dbHelper.getUserById(currentUserId);
            if (user != null) {
                textViewWelcome.setText("Bonjour " + user.getPrenom() + " !");
                textViewPoints.setText(user.getScoreTotal() + " pts");
                textViewNiveau.setText(user.getNiveau());

                double totalCo2 = dbHelper.getTotalCo2Economise(currentUserId);
                textViewCo2.setText(String.format("%.1f kg CO2", totalCo2));
            }
        }
    }

    private void setupListeners() {
        buttonNewAction.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, NewActionActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivityForResult(intent, 1);
        });

        buttonDefis.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, DefisActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });

        buttonMesDefis.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, MesDefisActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });

        buttonStats.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, StatsActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });

        buttonHistory.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HistoryActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });

        buttonLogout.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
            Toast.makeText(this, "À bientôt !", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            loadUserData();
            Toast.makeText(this, "Nouvelle action enregistrée !", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }
}