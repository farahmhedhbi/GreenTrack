package com.example.greentrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.greentrack.entities.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "db_GreenTrack";
    private static final int DB_VERSION = 1;

    // Noms des tables
    private final String TABLE_UTILISATEURS = "Utilisateurs";
    private final String TABLE_CATEGORIES = "Categories";
    private final String TABLE_ACTIONS = "Actions";
    private final String TABLE_DEFIS = "Defis";
    private final String TABLE_PARTICIPATION = "Participation";

    // Compte admin statique
    private static final String ADMIN_EMAIL = "admin@greentrack.com";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String ADMIN_USER_ID = "ADMIN_001";

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table Utilisateurs
        String createUtilisateurs = "CREATE TABLE " + TABLE_UTILISATEURS + " (" +
                "user_id TEXT PRIMARY KEY," +
                "nom TEXT NOT NULL," +
                "prenom TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "mot_de_passe TEXT NOT NULL," +
                "score_total INTEGER DEFAULT 0," +
                "niveau TEXT DEFAULT 'débutant'," +
                "date_inscription TEXT NOT NULL," +
                "role TEXT DEFAULT 'user')";  // Ajout du rôle
        db.execSQL(createUtilisateurs);

        // Table Categories
        String createCategories = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                "categorie_id TEXT PRIMARY KEY," +
                "nom_categorie TEXT NOT NULL," +
                "poids_co2 REAL NOT NULL," +
                "points_par_unite INTEGER NOT NULL)";
        db.execSQL(createCategories);

        // Table Actions
        String createActions = "CREATE TABLE " + TABLE_ACTIONS + " (" +
                "action_id TEXT PRIMARY KEY," +
                "user_id TEXT NOT NULL," +
                "categorie_id TEXT NOT NULL," +
                "type_action TEXT NOT NULL," +
                "quantite REAL NOT NULL," +
                "date_action TEXT NOT NULL," +
                "points_gagnes INTEGER NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES " + TABLE_UTILISATEURS + "(user_id)," +
                "FOREIGN KEY (categorie_id) REFERENCES " + TABLE_CATEGORIES + "(categorie_id))";
        db.execSQL(createActions);

        // Table Defis
        String createDefis = "CREATE TABLE " + TABLE_DEFIS + " (" +
                "defi_id TEXT PRIMARY KEY," +
                "titre TEXT NOT NULL," +
                "description TEXT," +
                "date_debut TEXT NOT NULL," +
                "date_fin TEXT NOT NULL," +
                "points_recompense INTEGER NOT NULL," +
                "statut TEXT DEFAULT 'actif')";
        db.execSQL(createDefis);

        // Table Participation
        String createParticipation = "CREATE TABLE " + TABLE_PARTICIPATION + " (" +
                "participation_id TEXT PRIMARY KEY," +
                "user_id TEXT NOT NULL," +
                "defi_id TEXT NOT NULL," +
                "date_participation TEXT NOT NULL," +
                "progression INTEGER DEFAULT 0," +
                "FOREIGN KEY (user_id) REFERENCES " + TABLE_UTILISATEURS + "(user_id)," +
                "FOREIGN KEY (defi_id) REFERENCES " + TABLE_DEFIS + "(defi_id))";
        db.execSQL(createParticipation);

        // Insérer les données initiales
        insertInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARTICIPATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEFIS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UTILISATEURS);
        onCreate(db);
    }

    private void insertInitialData(SQLiteDatabase db) {
        // Insertion du compte admin
        ContentValues adminCV = new ContentValues();
        adminCV.put("user_id", ADMIN_USER_ID);
        adminCV.put("nom", "Administrateur");
        adminCV.put("prenom", "System");
        adminCV.put("email", ADMIN_EMAIL);
        adminCV.put("mot_de_passe", ADMIN_PASSWORD);
        adminCV.put("score_total", 0);
        adminCV.put("niveau", "admin");
        adminCV.put("date_inscription", new Date().toString());
        adminCV.put("role", "admin");
        db.insert(TABLE_UTILISATEURS, null, adminCV);

        // Insertion des catégories
        insertCategory(db, "CAT_TRANSPORT", "Transport", 0.2, 5);
        insertCategory(db, "CAT_ALIMENTATION", "Alimentation", 2.5, 10);
        insertCategory(db, "CAT_ENERGIE", "Énergie", 0.4, 8);
        insertCategory(db, "CAT_DECHETS", "Déchets", 1.0, 15);

        // Insertion des défis
        insertDefi(db, "DEFI_VELO", "Semaine Vélo",
                "10 trajets vélo en 7 jours", "2024-01-22", "2024-01-28", 200);
        insertDefi(db, "DEFI_VEGETARIEN", "Défi Végétarien",
                "5 repas végétariens cette semaine", "2024-01-22", "2024-01-28", 150);
        insertDefi(db, "DEFI_RECYCLAGE", "Challenge Recyclage",
                "Recycler 20 items cette semaine", "2024-01-22", "2024-01-28", 180);
    }

    private void insertCategory(SQLiteDatabase db, String id, String nom, double co2, int points) {
        ContentValues cv = new ContentValues();
        cv.put("categorie_id", id);
        cv.put("nom_categorie", nom);
        cv.put("poids_co2", co2);
        cv.put("points_par_unite", points);
        db.insert(TABLE_CATEGORIES, null, cv);
    }

    private void insertDefi(SQLiteDatabase db, String id, String titre, String description,
                            String debut, String fin, int points) {
        ContentValues cv = new ContentValues();
        cv.put("defi_id", id);
        cv.put("titre", titre);
        cv.put("description", description);
        cv.put("date_debut", debut);
        cv.put("date_fin", fin);
        cv.put("points_recompense", points);
        db.insert(TABLE_DEFIS, null, cv);
    }

    // ==================== METHODES AUTHENTIFICATION ====================

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_UTILISATEURS +
                        " WHERE email = ? AND mot_de_passe = ?",
                new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String getUserRole(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM " + TABLE_UTILISATEURS +
                " WHERE email = ?", new String[]{email});

        String role = "user";
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    public boolean isAdmin(String email, String password) {
        return ADMIN_EMAIL.equals(email) && ADMIN_PASSWORD.equals(password);
    }

    // ==================== METHODES UTILISATEURS ====================

    public boolean addUser(Utilisateur user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", user.getUserId());
        cv.put("nom", user.getNom());
        cv.put("prenom", user.getPrenom());
        cv.put("email", user.getEmail());
        cv.put("mot_de_passe", user.getMotDePasse());
        cv.put("score_total", user.getScoreTotal());
        cv.put("niveau", user.getNiveau());
        cv.put("date_inscription", dateFormat.format(user.getDateInscription()));
        cv.put("role", "user");

        try {
            long result = db.insert(TABLE_UTILISATEURS, null, cv);
            return result != -1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Utilisateur getUserById(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_UTILISATEURS +
                " WHERE user_id = ?", new String[]{userId});

        Utilisateur user = null;
        if (cursor != null && cursor.moveToFirst()) {
            try {
                user = new Utilisateur(
                        cursor.getString(0), // user_id
                        cursor.getString(1), // nom
                        cursor.getString(2), // prenom
                        cursor.getString(3), // email
                        cursor.getString(4), // mot_de_passe
                        cursor.getInt(5),    // score_total
                        cursor.getString(6), // niveau
                        new Date() // Date par défaut
                );
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                cursor.close();
            }
        }
        return user;
    }

    public Utilisateur getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_UTILISATEURS +
                " WHERE email = ?", new String[]{email});

        Utilisateur user = null;
        if (cursor != null && cursor.moveToFirst()) {
            try {
                user = new Utilisateur(
                        cursor.getString(0), // user_id
                        cursor.getString(1), // nom
                        cursor.getString(2), // prenom
                        cursor.getString(3), // email
                        cursor.getString(4), // mot_de_passe
                        cursor.getInt(5),    // score_total
                        cursor.getString(6), // niveau
                        new Date() // Date par défaut
                );
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                cursor.close();
            }
        }
        return user;
    }

    public boolean updateUserScore(String userId, int newScore) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("score_total", newScore);

        String niveau = "débutant";
        if (newScore >= 500) niveau = "éco-expert";
        else if (newScore >= 200) niveau = "éco-warrior";
        else if (newScore >= 100) niveau = "éco-aventurier";
        cv.put("niveau", niveau);

        int result = db.update(TABLE_UTILISATEURS, cv, "user_id = ?", new String[]{userId});
        return result > 0;
    }

    public List<Utilisateur> getAllUsers() {
        List<Utilisateur> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_UTILISATEURS + " WHERE role = 'user'", null);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    Utilisateur user = new Utilisateur(
                            cursor.getString(0), // user_id
                            cursor.getString(1), // nom
                            cursor.getString(2), // prenom
                            cursor.getString(3), // email
                            cursor.getString(4), // mot_de_passe
                            cursor.getInt(5),    // score_total
                            cursor.getString(6), // niveau
                            new Date() // Date actuelle
                    );
                    users.add(user);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return users;
    }

    // ==================== METHODES CATEGORIES (ADMIN) ====================

    public List<Categorie> getAllCategories() {
        List<Categorie> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES, null);

        while (cursor.moveToNext()) {
            Categorie categorie = new Categorie(
                    cursor.getString(0), // categorie_id
                    cursor.getString(1), // nom_categorie
                    cursor.getDouble(2), // poids_co2
                    cursor.getInt(3)     // points_par_unite
            );
            categories.add(categorie);
        }
        cursor.close();
        return categories;
    }

    public boolean addCategory(Categorie categorie) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("categorie_id", categorie.getCategorieId());
        cv.put("nom_categorie", categorie.getNomCategorie());
        cv.put("poids_co2", categorie.getPoidsCo2());
        cv.put("points_par_unite", categorie.getPointsParUnite());

        long result = db.insert(TABLE_CATEGORIES, null, cv);
        return result != -1;
    }

    public boolean updateCategory(String categorieId, String nom, double poidsCo2, int points) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nom_categorie", nom);
        cv.put("poids_co2", poidsCo2);
        cv.put("points_par_unite", points);

        int result = db.update(TABLE_CATEGORIES, cv, "categorie_id = ?", new String[]{categorieId});
        return result > 0;
    }

    public boolean deleteCategory(String categorieId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CATEGORIES, "categorie_id = ?", new String[]{categorieId});
        return result > 0;
    }

    // ==================== METHODES DEFIS (ADMIN) ====================

    public List<Defi> getAllDefis() {
        List<Defi> defis = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DEFIS, null);

        while (cursor.moveToNext()) {
            Defi defi = new Defi(
                    cursor.getString(0), // defi_id
                    cursor.getString(1), // titre
                    cursor.getString(2), // description
                    new Date(), // date_debut
                    new Date(), // date_fin
                    cursor.getInt(5),    // points_recompense
                    cursor.getString(6)  // statut
            );
            defis.add(defi);
        }
        cursor.close();
        return defis;
    }

    public boolean addDefi(Defi defi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("defi_id", defi.getDefiId());
        cv.put("titre", defi.getTitre());
        cv.put("description", defi.getDescription());
        cv.put("date_debut", defi.getDateDebut().toString());
        cv.put("date_fin", defi.getDateFin().toString());
        cv.put("points_recompense", defi.getPointsRecompense());
        cv.put("statut", defi.getStatut());

        long result = db.insert(TABLE_DEFIS, null, cv);
        return result != -1;
    }

    public boolean updateDefi(String defiId, String titre, String description, int points) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("titre", titre);
        cv.put("description", description);
        cv.put("points_recompense", points);

        int result = db.update(TABLE_DEFIS, cv, "defi_id = ?", new String[]{defiId});
        return result > 0;
    }

    public boolean deleteDefi(String defiId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_DEFIS, "defi_id = ?", new String[]{defiId});
        return result > 0;
    }

    // ==================== METHODES ACTIONS ====================

    public boolean addAction(Action action) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("action_id", action.getActionId());
        cv.put("user_id", action.getUserId());
        cv.put("categorie_id", action.getCategorieId());
        cv.put("type_action", action.getTypeAction());
        cv.put("quantite", action.getQuantite());
        cv.put("date_action", action.getDateAction().toString());
        cv.put("points_gagnes", action.getPointsGagnes());

        long result = db.insert(TABLE_ACTIONS, null, cv);

        if (result != -1) {
            Utilisateur user = getUserById(action.getUserId());
            if (user != null) {
                int newScore = user.getScoreTotal() + action.getPointsGagnes();
                updateUserScore(action.getUserId(), newScore);
            }
            return true;
        }
        return false;
    }

    public List<Action> getRecentActions(String userId, int limit) {
        List<Action> actions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ACTIONS +
                        " WHERE user_id = ? ORDER BY date_action DESC LIMIT ?",
                new String[]{userId, String.valueOf(limit)});

        while (cursor.moveToNext()) {
            Action action = new Action(
                    cursor.getString(0), // action_id
                    cursor.getString(1), // user_id
                    cursor.getString(2), // categorie_id
                    cursor.getString(3), // type_action
                    cursor.getDouble(4), // quantite
                    new Date(), // date_action
                    cursor.getInt(6)     // points_gagnes
            );
            actions.add(action);
        }
        cursor.close();
        return actions;
    }

    public double getTotalCo2Economise(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(a.quantite * c.poids_co2) " +
                        "FROM " + TABLE_ACTIONS + " a " +
                        "JOIN " + TABLE_CATEGORIES + " c ON a.categorie_id = c.categorie_id " +
                        "WHERE a.user_id = ?",
                new String[]{userId}
        );

        double totalCo2 = 0;
        if (cursor.moveToFirst()) {
            totalCo2 = cursor.getDouble(0);
        }
        cursor.close();
        return totalCo2;
    }

    public List<Action> getAllActions() {
        List<Action> actions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ACTIONS + " ORDER BY date_action DESC", null);

        while (cursor.moveToNext()) {
            Action action = new Action(
                    cursor.getString(0), // action_id
                    cursor.getString(1), // user_id
                    cursor.getString(2), // categorie_id
                    cursor.getString(3), // type_action
                    cursor.getDouble(4), // quantite
                    new Date(), // date_action
                    cursor.getInt(6)     // points_gagnes
            );
            actions.add(action);
        }
        cursor.close();
        return actions;
    }

    // ==================== METHODES PARTICIPATION ====================

    public boolean rejoindreDefi(String userId, String defiId) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PARTICIPATION +
                        " WHERE user_id = ? AND defi_id = ?",
                new String[]{userId, defiId});

        if (cursor.getCount() > 0) {
            cursor.close();
            return false;
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("participation_id", "PART_" + System.currentTimeMillis());
        cv.put("user_id", userId);
        cv.put("defi_id", defiId);
        cv.put("date_participation", new Date().toString());
        cv.put("progression", 0);

        long result = db.insert(TABLE_PARTICIPATION, null, cv);
        return result != -1;
    }

    // ==================== METHODES STATISTIQUES ADMIN ====================

    public int getTotalUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_UTILISATEURS + " WHERE role = 'user'", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getTotalActions() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ACTIONS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public double getTotalCo2Saved() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(a.quantite * c.poids_co2) " +
                        "FROM " + TABLE_ACTIONS + " a " +
                        "JOIN " + TABLE_CATEGORIES + " c ON a.categorie_id = c.categorie_id",
                null
        );
        double totalCo2 = 0;
        if (cursor.moveToFirst()) {
            totalCo2 = cursor.getDouble(0);
        }
        cursor.close();
        return totalCo2;
    }

    // Dans DBHelper.java - Ajouter ces méthodes

// ==================== METHODES SCENARIO UTILISATEUR ====================

    public List<Action> getActionsByUser(String userId) {
        List<Action> actions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ACTIONS +
                        " WHERE user_id = ? ORDER BY date_action DESC",
                new String[]{userId});

        while (cursor.moveToNext()) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
                Date dateAction = dateFormat.parse(cursor.getString(5));

                Action action = new Action(
                        cursor.getString(0), // action_id
                        cursor.getString(1), // user_id
                        cursor.getString(2), // categorie_id
                        cursor.getString(3), // type_action
                        cursor.getDouble(4), // quantite
                        dateAction,          // date_action
                        cursor.getInt(6)     // points_gagnes
                );
                actions.add(action);
            } catch (ParseException e) {
                e.printStackTrace();
                // Fallback si le parsing échoue
                Action action = new Action(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        new Date(),
                        cursor.getInt(6)
                );
                actions.add(action);
            }
        }
        cursor.close();
        return actions;
    }

    public List<Participation> getParticipationsByUser(String userId) {
        List<Participation> participations = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PARTICIPATION +
                " WHERE user_id = ?", new String[]{userId});

        while (cursor.moveToNext()) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
                Date dateParticipation = dateFormat.parse(cursor.getString(3));

                Participation participation = new Participation(
                        cursor.getString(0), // participation_id
                        cursor.getString(1), // user_id
                        cursor.getString(2), // defi_id
                        dateParticipation,   // date_participation
                        cursor.getInt(4)     // progression
                );
                participations.add(participation);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        cursor.close();
        return participations;
    }

    public Defi getDefiById(String defiId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DEFIS +
                " WHERE defi_id = ?", new String[]{defiId});

        Defi defi = null;
        if (cursor.moveToFirst()) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDebut = dateFormat.parse(cursor.getString(3));
                Date dateFin = dateFormat.parse(cursor.getString(4));

                defi = new Defi(
                        cursor.getString(0), // defi_id
                        cursor.getString(1), // titre
                        cursor.getString(2), // description
                        dateDebut,           // date_debut
                        dateFin,             // date_fin
                        cursor.getInt(5),    // points_recompense
                        cursor.getString(6)  // statut
                );
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        cursor.close();
        return defi;
    }

    public boolean updateProgressionDefi(String userId, String defiId, int nouvelleProgression) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("progression", nouvelleProgression);

        int result = db.update(TABLE_PARTICIPATION, cv,
                "user_id = ? AND defi_id = ?",
                new String[]{userId, defiId});
        return result > 0;
    }

    public Categorie getCategorieById(String categorieId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES +
                " WHERE categorie_id = ?", new String[]{categorieId});

        Categorie categorie = null;
        if (cursor.moveToFirst()) {
            categorie = new Categorie(
                    cursor.getString(0), // categorie_id
                    cursor.getString(1), // nom_categorie
                    cursor.getDouble(2), // poids_co2
                    cursor.getInt(3)     // points_par_unite
            );
        }
        cursor.close();
        return categorie;
    }
    // Dans DBHelper.java - Ajouter ces méthodes

    // Vérifier si une action correspond à un défi en cours
    public boolean actionCorrespondAuDefi(String userId, String typeAction, String defiId) {
        Defi defi = getDefiById(defiId);
        if (defi == null) return false;

        // Logique de correspondance selon le type de défi
        switch (defiId) {
            case "DEFI_VELO":
                return typeAction.equals("Vélo");
            case "DEFI_VEGETARIEN":
                return typeAction.equals("Repas végétarien") || typeAction.equals("Repas végétalien");
            case "DEFI_RECYCLAGE":
                return typeAction.equals("Recyclage") || typeAction.equals("Réduction déchets");
            default:
                return false;
        }
    }

    // Mettre à jour la progression d'un défi
    public boolean incrementerProgressionDefi(String userId, String typeAction) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Récupérer toutes les participations actives de l'utilisateur
        List<Participation> participations = getParticipationsByUser(userId);

        for (Participation participation : participations) {
            Defi defi = getDefiById(participation.getDefiId());
            if (defi != null && defi.getStatut().equals("actif")) {
                // Vérifier si l'action correspond au défi
                if (actionCorrespondAuDefi(userId, typeAction, defi.getDefiId())) {
                    int nouvelleProgression = participation.getProgression() + 1;

                    // Mettre à jour la progression
                    ContentValues cv = new ContentValues();
                    cv.put("progression", nouvelleProgression);

                    int result = db.update(TABLE_PARTICIPATION, cv,
                            "user_id = ? AND defi_id = ?",
                            new String[]{userId, defi.getDefiId()});

                    // Vérifier si le défi est complété
                    if (nouvelleProgression >= getObjectifDefi(defi.getDefiId())) {
                        completerDefi(userId, defi.getDefiId());
                    }

                    return result > 0;
                }
            }
        }
        return false;
    }

    // Obtenir l'objectif d'un défi
    public int getObjectifDefi(String defiId) {
        switch (defiId) {
            case "DEFI_VELO":
                return 10; // 10 trajets vélo
            case "DEFI_VEGETARIEN":
                return 5;  // 5 repas végétariens
            case "DEFI_RECYCLAGE":
                return 20; // 20 items recyclés
            default:
                return 0;
        }
    }

    // Compléter un défi et attribuer les points
    public boolean completerDefi(String userId, String defiId) {
        SQLiteDatabase db = this.getWritableDatabase();

        Defi defi = getDefiById(defiId);
        if (defi == null) return false;

        // Marquer le défi comme complété (vous pouvez ajouter un champ "est_complete" dans Participation)
        ContentValues cv = new ContentValues();
        cv.put("progression", getObjectifDefi(defiId)); // Assurer la progression maximale

        int result = db.update(TABLE_PARTICIPATION, cv,
                "user_id = ? AND defi_id = ?",
                new String[]{userId, defiId});

        if (result > 0) {
            // Attribuer les points de récompense
            Utilisateur user = getUserById(userId);
            if (user != null) {
                int nouveauScore = user.getScoreTotal() + defi.getPointsRecompense();
                updateUserScore(userId, nouveauScore);
            }
            return true;
        }
        return false;
    }

    // Vérifier si un défi est complété
    public boolean estDefiComplete(String userId, String defiId) {
        Participation participation = getParticipation(userId, defiId);
        if (participation == null) return false;

        return participation.getProgression() >= getObjectifDefi(defiId);
    }

    // Obtenir une participation spécifique
    public Participation getParticipation(String userId, String defiId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PARTICIPATION +
                " WHERE user_id = ? AND defi_id = ?", new String[]{userId, defiId});

        Participation participation = null;
        if (cursor.moveToFirst()) {
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US);
                Date dateParticipation = dateFormat.parse(cursor.getString(3));

                participation = new Participation(
                        cursor.getString(0), // participation_id
                        cursor.getString(1), // user_id
                        cursor.getString(2), // defi_id
                        dateParticipation,   // date_participation
                        cursor.getInt(4)     // progression
                );
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        cursor.close();
        return participation;
    }
}