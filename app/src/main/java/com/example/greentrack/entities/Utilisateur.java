package com.example.greentrack.entities;

import java.util.Date;

public class Utilisateur {
    private String userId;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private int scoreTotal;
    private String niveau;
    private Date dateInscription;

    public Utilisateur() {}

    public Utilisateur(String userId, String nom, String prenom, String email,
                       String motDePasse, int scoreTotal, String niveau, Date dateInscription) {
        this.userId = userId;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.scoreTotal = scoreTotal;
        this.niveau = niveau;
        this.dateInscription = dateInscription;
    }


    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public int getScoreTotal() { return scoreTotal; }
    public void setScoreTotal(int scoreTotal) { this.scoreTotal = scoreTotal; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public Date getDateInscription() { return dateInscription; }
    public void setDateInscription(Date dateInscription) { this.dateInscription = dateInscription; }
}
