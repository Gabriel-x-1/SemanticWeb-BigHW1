package com.seweb.reciperecommender.controller;

import com.seweb.reciperecommender.model.Recipe;
import com.seweb.reciperecommender.model.RecipeForm;
import com.seweb.reciperecommender.model.UserForm;
import com.seweb.reciperecommender.service.XmlDataService;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class WebController {

    private final XmlDataService xmlDataService;

    public WebController(XmlDataService xmlDataService) {
        this.xmlDataService = xmlDataService;
    }

    // Keep both form objects always available for Thymeleaf binding.
    @ModelAttribute("recipeForm")
    public RecipeForm recipeForm() {
        return new RecipeForm();
    }

    @ModelAttribute("userForm")
    public UserForm userForm() {
        return new UserForm();
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("recipes", xmlDataService.getAllRecipes());
        model.addAttribute("users", xmlDataService.getAllUsers());
        model.addAttribute("firstUser", xmlDataService.getFirstUser());
        model.addAttribute("cuisineOptions", xmlDataService.getCuisineOptions());
        return "index";
    }

    @PostMapping("/recipes")
    public String addRecipe(@Valid @ModelAttribute("recipeForm") RecipeForm recipeForm,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("recipes", xmlDataService.getAllRecipes());
            model.addAttribute("users", xmlDataService.getAllUsers());
            model.addAttribute("firstUser", xmlDataService.getFirstUser());
            model.addAttribute("cuisineOptions", xmlDataService.getCuisineOptions());
            model.addAttribute("userForm", new UserForm());
            return "index";
        }

        xmlDataService.addRecipe(recipeForm);
        redirectAttributes.addFlashAttribute("successMessage", "Recipe added and saved to XML.");
        return "redirect:/";
    }

    @PostMapping("/users")
    public String addUser(@Valid @ModelAttribute("userForm") UserForm userForm,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("recipes", xmlDataService.getAllRecipes());
            model.addAttribute("users", xmlDataService.getAllUsers());
            model.addAttribute("firstUser", xmlDataService.getFirstUser());
            model.addAttribute("cuisineOptions", xmlDataService.getCuisineOptions());
            model.addAttribute("recipeForm", new RecipeForm());
            return "index";
        }

        boolean wasSaved = xmlDataService.addUser(userForm);
        if (wasSaved) {
            redirectAttributes.addFlashAttribute("successMessage", "User saved to XML.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "User already exists. Duplicate was not saved.");
        }
        return "redirect:/";
    }

    @GetMapping("/recommendations/skill")
    public String recommendationsBySkill(Model model) {
        List<Recipe> recipes = xmlDataService.recommendByFirstUserSkill();
        model.addAttribute("title", "Recommendations By First User Skill");
        model.addAttribute("recipes", recipes);
        model.addAttribute("firstUser", xmlDataService.getFirstUser());
        return "recommendations";
    }

    @GetMapping("/recommendations/skill-cuisine")
    public String recommendationsBySkillAndCuisine(Model model) {
        List<Recipe> recipes = xmlDataService.recommendByFirstUserSkillAndCuisine();
        model.addAttribute("title", "Recommendations By First User Skill + Preferred Cuisine");
        model.addAttribute("recipes", recipes);
        model.addAttribute("firstUser", xmlDataService.getFirstUser());
        return "recommendations";
    }

    @GetMapping("/recipes/{id}")
    public String recipeDetails(@PathVariable("id") String recipeId, Model model) {
        Recipe recipe = xmlDataService.getRecipeById(recipeId).orElse(null);
        model.addAttribute("recipe", recipe);
        return "recipe-detail";
    }

    @GetMapping("/recipes/cuisine")
    public String recipesByCuisine(@RequestParam(name = "cuisine", required = false) String cuisine, Model model) {
        model.addAttribute("cuisineOptions", xmlDataService.getCuisineOptions());
        model.addAttribute("selectedCuisine", cuisine);
        if (cuisine == null || cuisine.isBlank()) {
            model.addAttribute("recipes", List.of());
        } else {
            model.addAttribute("recipes", xmlDataService.getRecipesByCuisine(cuisine));
        }
        return "cuisine-filter";
    }

    @GetMapping("/xsl-view")
    public String xslView(@RequestParam(name = "userId", required = false) String userId, Model model) {
        String selectedUserId = (userId == null || userId.isBlank())
                ? xmlDataService.getFirstUser().getId()
                : userId;

        model.addAttribute("users", xmlDataService.getAllUsers());
        model.addAttribute("selectedUserId", selectedUserId);
        model.addAttribute("xslHtml", xmlDataService.transformRecipesWithXsl(selectedUserId));
        return "xsl-view";
    }
}
