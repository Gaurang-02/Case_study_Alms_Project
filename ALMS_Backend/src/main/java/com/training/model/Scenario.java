package com.training.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="Scenario")
public class Scenario {
	
	@Id
    private int scenarioId;

    @ManyToOne
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    private String scenarioName;
    private double rateChange;
    private String description;

    public Scenario() {
    }

    public Scenario(int scenarioId, User createdBy, String scenarioName, double rateChange, String description) {
        this.scenarioId = scenarioId;
        this.createdBy = createdBy;
        this.scenarioName = scenarioName;
        this.rateChange = rateChange;
        this.description = description;
    }

    public int getScenarioId() { return scenarioId; }
    public void setScenarioId(int scenarioId) { this.scenarioId = scenarioId; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public String getScenarioName() { return scenarioName; }
    public void setScenarioName(String scenarioName) { this.scenarioName = scenarioName; }

    public double getRateChange() { return rateChange; }
    public void setRateChange(double rateChange) { this.rateChange = rateChange; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Scenario{" +
                "scenarioId=" + scenarioId +
                ", scenarioName='" + scenarioName + 
                ", rateChange=" + rateChange +
                ", description='" + description + 
                '}';
    }
}
