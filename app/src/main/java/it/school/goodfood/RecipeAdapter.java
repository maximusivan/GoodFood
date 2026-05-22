package it.school.goodfood;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipes;

    public RecipeAdapter(List<Recipe> recipes) {
        this.recipes = recipes;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);

        holder.tvTitle.setText(recipe.getTitle());

        // Загружаем изображение через Glide
        Glide.with(holder.itemView.getContext())
                .load(recipe.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.ivImage);

        // Ингредиенты
        StringBuilder ingredientsText = new StringBuilder();
        for (String ingredient : recipe.getIngredients()) {
            ingredientsText.append("• ").append(ingredient).append("\n");
        }
        holder.tvIngredients.setText(ingredientsText.toString());

        // Инструкции
        holder.tvInstructions.setText(recipe.getInstructions());
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        ImageView ivImage;
        TextView tvIngredients;
        TextView tvInstructions;

        RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRecipeTitle);
            ivImage = itemView.findViewById(R.id.ivRecipeImage);
            tvIngredients = itemView.findViewById(R.id.tvIngredients);
            tvInstructions = itemView.findViewById(R.id.tvInstructions);
        }
    }
}