package it.school.goodfood;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {
    @GET("search.php")
    Call<MealResponse> searchMeals(@Query("s") String query);

    @GET("filter.php")
    Call<CategoryResponse> filterByCategory(@Query("c") String category);

    class MealResponse {
        public List<Meal> meals;
    }

    class CategoryResponse {
        public List<Meal> meals;
    }

    class Meal {
        public String idMeal;
        public String strMeal;
        public String strMealThumb;
        public String strInstructions;
        public String strIngredient1;
        public String strIngredient2;
        public String strIngredient3;
        public String strIngredient4;
        public String strIngredient5;
        public String strIngredient6;
        public String strIngredient7;
        public String strIngredient8;
        public String strIngredient9;
        public String strIngredient10;
    }
}