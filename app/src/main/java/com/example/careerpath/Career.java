package com.example.careerpath;

public class Career {
    private int careerID;
    private String title;
    private String description;
    private int requiredAPS;
    private boolean isSelected;

    public Career(int careerID, String title, String description, int requiredAPS, boolean isSelected) {
        this.careerID = careerID;
        this.title = title;
        this.description = description;
        this.requiredAPS = requiredAPS;
        this.isSelected = isSelected;
    }

    // Getters and setters
    public int getCareerID() { return careerID; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getRequiredAPS() { return requiredAPS; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}
