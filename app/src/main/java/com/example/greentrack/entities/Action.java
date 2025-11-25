package com.example.greentrack.entities;

import java.util.Date;

public class Action {
    private String actionId;
    private String userId;
    private String categorieId;
    private String typeAction;
    private double quantite;
    private Date dateAction;
    private int pointsGagnes;

    public Action() {}

    public Action(String actionId, String userId, String categorieId, String typeAction,
                  double quantite, Date dateAction, int pointsGagnes) {
        this.actionId = actionId;
        this.userId = userId;
        this.categorieId = categorieId;
        this.typeAction = typeAction;
        this.quantite = quantite;
        this.dateAction = dateAction;
        this.pointsGagnes = pointsGagnes;
    }


    public String getActionId() { return actionId; }
    public void setActionId(String actionId) { this.actionId = actionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }

    public String getTypeAction() { return typeAction; }
    public void setTypeAction(String typeAction) { this.typeAction = typeAction; }

    public double getQuantite() { return quantite; }
    public void setQuantite(double quantite) { this.quantite = quantite; }

    public Date getDateAction() { return dateAction; }
    public void setDateAction(Date dateAction) { this.dateAction = dateAction; }

    public int getPointsGagnes() { return pointsGagnes; }
    public void setPointsGagnes(int pointsGagnes) { this.pointsGagnes = pointsGagnes; }
}
