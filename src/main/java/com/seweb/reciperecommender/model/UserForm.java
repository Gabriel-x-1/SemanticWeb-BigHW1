package com.seweb.reciperecommender.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class UserForm {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must have 2-50 characters")
    private String name;

    @NotBlank(message = "Surname is required")
    @Size(min = 2, max = 50, message = "Surname must have 2-50 characters")
    private String surname;

    @NotBlank(message = "Cooking skill level is required")
    @Pattern(regexp = "Beginner|Intermediate|Advanced", message = "Skill must be Beginner, Intermediate or Advanced")
    private String cookingSkillLevel;

    @NotBlank(message = "Preferred cuisine is required")
    private String preferredCuisine;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getCookingSkillLevel() {
        return cookingSkillLevel;
    }

    public void setCookingSkillLevel(String cookingSkillLevel) {
        this.cookingSkillLevel = cookingSkillLevel;
    }

    public String getPreferredCuisine() {
        return preferredCuisine;
    }

    public void setPreferredCuisine(String preferredCuisine) {
        this.preferredCuisine = preferredCuisine;
    }
}
