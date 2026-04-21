package com.seweb.reciperecommender.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class RecipeForm {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 120, message = "Title must have 3-120 characters")
    private String title;

    @NotBlank(message = "Cuisine type 1 is required")
    private String cuisineOne;

    @NotBlank(message = "Cuisine type 2 is required")
    private String cuisineTwo;

    @NotBlank(message = "Difficulty is required")
    @Pattern(regexp = "Beginner|Intermediate|Advanced", message = "Difficulty must be Beginner, Intermediate or Advanced")
    private String difficulty;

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
