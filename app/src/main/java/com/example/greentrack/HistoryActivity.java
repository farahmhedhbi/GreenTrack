package com.example.greentrack;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Action;
import com.example.greentrack.entities.Categorie;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout layoutHistory;
    private DBHelper dbHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DBHelper(this);
        currentUserId = getIntent().getStringExtra("USER_ID");

        initViews();
        loadUserHistory();
    }

    private void initViews() {
        layoutHistory = findViewById(R.id.layoutHistory);
    }

    private void loadUserHistory() {
        List<Action> actions = dbHelper.getActionsByUser(currentUserId);

        if (actions.isEmpty()) {
            showEmptyMessage();
            return;
        }

        for (Action action : actions) {
            addActionCard(action);
        }
    }

    private void addActionCard(Action action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.card_background);
        card.setPadding(24, 20, 24, 20);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(16, 8, 16, 12);
        card.setLayoutParams(params);

        // Type d'action
        TextView textType = new TextView(this);
        textType.setText(action.getTypeAction());
        textType.setTextSize(18);
        textType.setTextColor(0xFF2E7D32);
        textType.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(textType);

        // Catégorie
        Categorie categorie = dbHelper.getCategorieById(action.getCategorieId());
        if (categorie != null) {
            TextView textCategorie = new TextView(this);
            textCategorie.setText("📁 " + categorie.getNomCategorie());
            textCategorie.setTextSize(14);
            textCategorie.setTextColor(0xFF666666);
            textCategorie.setPadding(0, 4, 0, 4);
            card.addView(textCategorie);
        }

        // Quantité et points
        TextView textDetails = new TextView(this);
        textDetails.setText("📊 Quantité: " + action.getQuantite() +
                " | 🎯 Points: +" + action.getPointsGagnes());
        textDetails.setTextSize(14);
        textDetails.setTextColor(0xFF4CAF50);
        textDetails.setPadding(0, 4, 0, 4);
        card.addView(textDetails);

        // Date
        TextView textDate = new TextView(this);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH);
        textDate.setText("📅 " + dateFormat.format(action.getDateAction()));
        textDate.setTextSize(12);
        textDate.setTextColor(0xFF888888);
        card.addView(textDate);

        layoutHistory.addView(card);
    }

    private void showEmptyMessage() {
        TextView textView = new TextView(this);
        textView.setText("Aucune action enregistrée pour le moment\n\n" +
                "Commencez par enregistrer votre première action écologique !");
        textView.setTextSize(16);
        textView.setTextColor(0xFF666666);
        textView.setPadding(32, 32, 32, 32);
        textView.setGravity(android.view.Gravity.CENTER);
        textView.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
        layoutHistory.addView(textView);
    }
}