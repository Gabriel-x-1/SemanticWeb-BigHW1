package com.seweb.reciperecommender.model;

public class Recipe {
    private String id;
    private String title;
    private String cuisineOne;
    private String cuisineTwo;
    private String difficulty;

    public Recipe() {
    }

    public Recipe(String id, String title, String cuisineOne, String cuisineTwo, String difficulty) {
        this.id = id;
        this.title = title;
        this.cuisineOne = cuisineOne;
        this.cuisineTwo = cuisineTwo;
        this.difficulty = difficulty;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCuisineOne() {
        return cuisineOne;
    }

    public void setCuisineOne(String cuisineOne) {
        this.cuisineOne = cuisineOne;
    }

    public String getCuisineTwo() {
        return cuisineTwo;
    }

    public void setCuisineTwo(String cuisineTwo) {
        this.cuisineTwo = cuisineTwo;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}
