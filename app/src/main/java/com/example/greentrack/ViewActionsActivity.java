package com.example.greentrack;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.greentrack.entities.Action;
import com.example.greentrack.entities.Utilisateur;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ViewActionsActivity extends AppCompatActivity {

    private LinearLayout layoutActions;
    private DBHelper dbHelper;
    private SimpleDateFormat dateFormat;
    private static final String TAG = "ViewActionsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_actions);

        dbHelper = new DBHelper(this);
        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);
        initViews();
        loadActions();
    }

    private void initViews() {
        layoutActions = findViewById(R.id.layoutActions);
    }

    private void loadActions() {
        layoutActions.removeAllViews();
        List<Action> actions = dbHelper.getAllActions();

        // Debug: Afficher le nombre d'actions
        Log.d(TAG, "Nombre d'actions trouvées: " + actions.size());

        if (actions.isEmpty()) {
            TextView textView = new TextView(this);
            textView.setText("Aucune action enregistrée");
            textView.setTextSize(16);
            textView.setTextColor(0xFF666666);
            textView.setPadding(32, 32, 32, 32);
            textView.setGravity(Gravity.CENTER);
            layoutActions.addView(textView);
            return;
        }

        for (Action action : actions) {
            addActionCard(action);
        }
    }

    private void addActionCard(Action action) {
        View cardView = getLayoutInflater().inflate(R.layout.item_action_admin, null);

        TextView textUser = cardView.findViewById(R.id.textUser);
        TextView textAction = cardView.findViewById(R.id.textAction);
        TextView textPoints = cardView.findViewById(R.id.textPoints);
        TextView textDate = cardView.findViewById(R.id.textDate);

        // Récupérer les informations utilisateur
        Utilisateur user = dbHelper.getUserById(action.getUserId());

        // Debug: Vérifier ce qui est récupéré
        Log.d(TAG, "Action UserID: " + action.getUserId());
        Log.d(TAG, "Utilisateur trouvé: " + (user != null));
        if (user != null) {
            Log.d(TAG, "Nom utilisateur: " + user.getPrenom() + " " + user.getNom());
        }

        String nomUser = (user != null) ? user.getPrenom() + " " + user.getNom() : "Utilisateur inconnu";

        textUser.setText("👤 " + nomUser);
        textAction.setText(action.getTypeAction() + " (" + action.getQuantite() + " unités)");
        textPoints.setText("+" + action.getPointsGagnes() + " points");
        textDate.setText(dateFormat.format(action.getDateAction()));

        layoutActions.addView(cardView);
    }
}