package com.gymcrm.model;

public class TrainingType {
    private String trainingTypeName;

    public TrainingType (String trainingTypeName){
        this.trainingTypeName = trainingTypeName;
    }

    public TrainingType (){}

    public String getTrainingTypeName() {
        return trainingTypeName;
    }

    public void setTrainingTypeName(String trainingTypeName) {
        this.trainingTypeName = trainingTypeName;
    }
}
