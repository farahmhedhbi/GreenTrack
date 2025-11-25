package com.example.greentrack.entities;

import java.util.Date;

public class Participation {
    private String participationId;
    private String userId;
    private String defiId;
    private Date dateParticipation;
    private int progression;

    public Participation() {}

    public Participation(String participationId, String userId, String defiId,
                         Date dateParticipation, int progression) {
        this.participationId = participationId;
        this.userId = userId;
        this.defiId = defiId;
        this.dateParticipation = dateParticipation;
        this.progression = progression;
    }


    public String getParticipationId() { return participationId; }
    public void setParticipationId(String participationId) { this.participationId = participationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDefiId() { return defiId; }
    public void setDefiId(String defiId) { this.defiId = defiId; }

    public Date getDateParticipation() { return dateParticipation; }
    public void setDateParticipation(Date dateParticipation) { this.dateParticipation = dateParticipation; }

    public int getProgression() { return progression; }
    public void setProgression(int progression) { this.progression = progression; }
}
