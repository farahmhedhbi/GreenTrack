package com.example.greentrack.entities;

import java.util.Date;

public class Defi {
    private String defiId;
    private String titre;
    private String description;
    private Date dateDebut;
    private Date dateFin;
    private int pointsRecompense;
    private String statut;

    public Defi() {}

    public Defi(String defiId, String titre, String description, Date dateDebut,
                Date dateFin, int pointsRecompense, String statut) {
        this.defiId = defiId;
        this.titre = titre;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.pointsRecompense = pointsRecompense;
        this.statut = statut;
    }


    public String getDefiId() { return defiId; }
    public void setDefiId(String defiId) { this.defiId = defiId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getDateDebut() { return dateDebut; }
    public void setDateDebut(Date dateDebut) { this.dateDebut = dateDebut; }

    public Date getDateFin() { return dateFin; }
    public void setDateFin(Date dateFin) { this.dateFin = dateFin; }

    public int getPointsRecompense() { return pointsRecompense; }
    public void setPointsRecompense(int pointsRecompense) { this.pointsRecompense = pointsRecompense; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}