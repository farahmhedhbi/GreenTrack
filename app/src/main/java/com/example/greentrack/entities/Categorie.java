package com.example.greentrack.entities;

public class Categorie {
    private String categorieId;
    private String nomCategorie;
    private double poidsCo2;
    private int pointsParUnite;

    public Categorie() {}

    public Categorie(String categorieId, String nomCategorie, double poidsCo2, int pointsParUnite) {
        this.categorieId = categorieId;
        this.nomCategorie = nomCategorie;
        this.poidsCo2 = poidsCo2;
        this.pointsParUnite = pointsParUnite;
    }


    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }

    public String getNomCategorie() { return nomCategorie; }
    public void setNomCategorie(String nomCategorie) { this.nomCategorie = nomCategorie; }

    public double getPoidsCo2() { return poidsCo2; }
    public void setPoidsCo2(double poidsCo2) { this.poidsCo2 = poidsCo2; }

    public int getPointsParUnite() { return pointsParUnite; }
    public void setPointsParUnite(int pointsParUnite) { this.pointsParUnite = pointsParUnite; }
}
