package it.school.goodfood;

import java.util.List;

public class Recipe {
    private int id;
    private String title;
    private String imageUrl;
    private List<String> ingredients;
    private String instructions;

    public Recipe(int id, String title, String imageUrl, List<String> ingredients, String instructions) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.ingredients = ingredients;
        this.instructions = instructions;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getImageUrl() { return imageUrl; }
    public List<String> getIngredients() { return ingredients; }
    public String getInstructions() { return instructions; }
}