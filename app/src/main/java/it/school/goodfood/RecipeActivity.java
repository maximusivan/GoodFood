package it.school.goodfood;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class RecipeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private List<Recipe> recipeList = new ArrayList<>();
    private ExecutorService executorService = Executors.newFixedThreadPool(5); // Увеличил до 5 потоков
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private SharedPreferences cache;
    private AtomicInteger loadedCount = new AtomicInteger(0);
    private int totalRecipes = 0;
    private ProgressBar progressBar;
    private long startTime;

    private static final String MY_EMAIL = "maximusivan13@gmail.com";

    // Кэш для переводов, чтобы не переводить одно и то же多次
    private SharedPreferences translationCache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        // Настройка строки состояния
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(android.R.color.transparent));
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }

        startTime = System.currentTimeMillis();

        cache = getSharedPreferences("recipe_cache_v11", MODE_PRIVATE);
        translationCache = getSharedPreferences("translation_cache_v1", MODE_PRIVATE);

        int dietId = getIntent().getIntExtra("diet_id", 1);
        String dietName = getIntent().getStringExtra("diet_name");

        setTitle("Рецепты: " + dietName);

        // Добавляем ProgressBar в layout (нужно добавить в XML)
        progressBar = new ProgressBar(this);
        progressBar.setVisibility(View.VISIBLE);

        recyclerView = findViewById(R.id.recyclerViewRecipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(recipeList);
        recyclerView.setAdapter(adapter);

        Toast.makeText(this, "Загрузка рецептов...", Toast.LENGTH_SHORT).show();

        loadRecipesFromInternet(dietId);
    }

    private void loadRecipesFromInternet(int dietId) {
        executorService.execute(() -> {
            try {
                List<JSONObject> meals = new ArrayList<>();
                String searchQuery = getSearchQueryForDiet(dietId);

                // Параллельная загрузка нескольких поисковых запросов
                List<String> searchQueries = getAlternativeQueries(dietId);
                for (String query : searchQueries) {
                    String urlString = "https://www.themealdb.com/api/json/v1/1/search.php?s=" + query;
                    List<JSONObject> fetchedMeals = fetchMealsFromUrlFast(urlString);
                    meals.addAll(fetchedMeals);
                    if (meals.size() >= 12) break;
                }

                // Если всё ещё мало рецептов, загружаем случайные, но с ограничением
                if (meals.size() < 8) {
                    int needed = Math.min(12 - meals.size(), 5); // Не более 5 случайных
                    meals.addAll(fetchRandomMealsFast(needed));
                }

                if (meals.isEmpty()) {
                    mainHandler.post(() -> {
                        Toast.makeText(RecipeActivity.this, "Не удалось загрузить рецепты", Toast.LENGTH_LONG).show();
                        finish();
                    });
                    return;
                }

                totalRecipes = Math.min(12, meals.size());
                loadedCount.set(0);

                // Ограничиваем количество параллельных переводов
                AtomicInteger activeTranslations = new AtomicInteger(0);
                int maxConcurrent = 3; // Не более 3 параллельных переводов

                for (int i = 0; i < totalRecipes; i++) {
                    final JSONObject meal = meals.get(i);

                    // Ждём, если слишком много активных переводов
                    while (activeTranslations.get() >= maxConcurrent) {
                        Thread.sleep(100);
                    }

                    activeTranslations.incrementAndGet();

                    executorService.submit(() -> {
                        try {
                            String mealId = meal.getString("idMeal");

                            // Быстрая проверка кэша
                            String cachedRecipe = cache.getString(mealId, null);
                            Recipe recipe;

                            if (cachedRecipe != null) {
                                recipe = recipeFromJson(cachedRecipe);
                                if (recipe != null) {
                                    addRecipeToDisplay(recipe);
                                    activeTranslations.decrementAndGet();
                                    return;
                                }
                            }

                            // Переводим с таймаутом
                            recipe = translateRecipeFast(meal);

                            if (recipe != null) {
                                cache.edit().putString(mealId, recipeToJson(recipe)).apply();
                                addRecipeToDisplay(recipe);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            activeTranslations.decrementAndGet();
                        }
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    Toast.makeText(RecipeActivity.this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    // Быстрая загрузка с таймаутом
    private List<JSONObject> fetchMealsFromUrlFast(String urlString) {
        List<JSONObject> meals = new ArrayList<>();
        try {
            String jsonResponse = fetchJsonFromUrlFast(urlString);
            if (jsonResponse != null) {
                JSONObject root = new JSONObject(jsonResponse);
                JSONArray mealsArray = root.optJSONArray("meals");
                if (mealsArray != null && mealsArray.length() > 0) {
                    for (int i = 0; i < Math.min(mealsArray.length(), 6); i++) {
                        meals.add(mealsArray.getJSONObject(i));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return meals;
    }

    // Быстрые случайные рецепты
    private List<JSONObject> fetchRandomMealsFast(int count) {
        List<JSONObject> meals = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            try {
                String urlString = "https://www.themealdb.com/api/json/v1/1/random.php";
                String jsonResponse = fetchJsonFromUrlFast(urlString);
                if (jsonResponse != null) {
                    JSONObject root = new JSONObject(jsonResponse);
                    JSONArray mealsArray = root.optJSONArray("meals");
                    if (mealsArray != null && mealsArray.length() > 0) {
                        meals.add(mealsArray.getJSONObject(0));
                    }
                }
                Thread.sleep(100); // Уменьшил задержку
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return meals;
    }

    // Быстрый запрос с коротким таймаутом
    private String fetchJsonFromUrlFast(String urlString) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000); // Уменьшил до 5 секунд
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", "GoodFoodApp/1.0");
            connection.connect();

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                return response.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        return null;
    }

    // Быстрый перевод с кэшированием
    private Recipe translateRecipeFast(JSONObject meal) throws Exception {
        int id = meal.getInt("idMeal");
        String titleEn = meal.getString("strMeal");
        String imageUrl = meal.getString("strMealThumb");

        // Переводим только заголовок
        String titleRu = translateCached(titleEn);

        // Ингредиенты переводим выборочно
        List<String> ingredientsRu = new ArrayList<>();
        for (int i = 1; i <= 10; i++) { // Только первые 10 ингредиентов
            String ingredient = meal.optString("strIngredient" + i, "");
            String measure = meal.optString("strMeasure" + i, "");

            if (ingredient != null && !ingredient.isEmpty() && !ingredient.equals("null")) {
                String line = (measure != null && !measure.trim().isEmpty() ? measure.trim() + " " : "") + ingredient;
                // Переводим только если нет в кэше
                String translatedLine = translateCached(line);
                ingredientsRu.add(translatedLine.trim());
            }
        }

        // Инструкции переводим с ограничением длины
        String instructionsEn = meal.getString("strInstructions");
        String instructionsRu = instructionsEn;

        // Переводим только первые 500 символов инструкций для скорости
        if (instructionsEn.length() > 500) {
            instructionsEn = instructionsEn.substring(0, 500);
        }
        instructionsRu = translateCached(instructionsEn);
        instructionsRu = formatInstructionsFast(instructionsRu);

        return new Recipe(id, titleRu, imageUrl, ingredientsRu, instructionsRu);
    }

    // Кэшированный перевод
    private String translateCached(String text) {
        if (text == null || text.isEmpty()) return "";

        // Проверяем кэш переводов
        String cacheKey = text.hashCode() + "";
        String cached = translationCache.getString(cacheKey, null);
        if (cached != null) {
            return cached;
        }

        // Если нет в кэше, переводим с таймаутом
        String translated = translateWithTimeout(text);
        if (translated != null && !translated.equals(text)) {
            translationCache.edit().putString(cacheKey, translated).apply();
            return translated;
        }

        return text;
    }

    // Перевод с таймаутом
    private String translateWithTimeout(String text) {
        final String[] result = {text};
        final boolean[] completed = {false};

        Thread translateThread = new Thread(() -> {
            try {
                String translated = translateWithMyMemoryFast(text);
                if (translated != null) {
                    result[0] = translated;
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                completed[0] = true;
            }
        });

        translateThread.start();

        try {
            translateThread.join(2000); // Ждём максимум 2 секунды
        } catch (InterruptedException e) {
            translateThread.interrupt();
        }

        return result[0];
    }

    // Быстрый перевод через MyMemory
    private String translateWithMyMemoryFast(String text) {
        if (text == null || text.isEmpty()) return "";
        if (text.length() > 500) text = text.substring(0, 500);

        HttpURLConnection connection = null;
        try {
            String encodedText = URLEncoder.encode(text, "UTF-8");
            String urlString = "https://api.mymemory.translated.net/get?q=" + encodedText +
                    "&langpair=en|ru&mt=1&de=" + URLEncoder.encode(MY_EMAIL, "UTF-8");

            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000); // 2 секунды таймаут
            connection.setReadTimeout(2000);
            connection.connect();

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                if (json.has("responseData")) {
                    JSONObject responseData = json.getJSONObject("responseData");
                    String translated = responseData.getString("translatedText");
                    if (translated != null && !translated.equals(text)) {
                        return translated;
                    }
                }
            }
        } catch (Exception e) {
            // Игнорируем ошибки
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        return null;
    }

    // Альтернативные поисковые запросы
    private List<String> getAlternativeQueries(int dietId) {
        List<String> queries = new ArrayList<>();
        String mainQuery = getSearchQueryForDiet(dietId);
        queries.add(mainQuery);

        // Добавляем альтернативные запросы
        switch (dietId) {
            case 1:
            case 9:
                queries.add("breast");
                queries.add("meat");
                break;
            case 2:
            case 13:
                queries.add("broth");
                queries.add("cream");
                break;
            case 3:
            case 8:
                queries.add("salad");
                queries.add("fresh");
                break;
            case 5:
            case 10:
                queries.add("salmon");
                queries.add("seafood");
                break;
            default:
                queries.add("main");
                queries.add("dish");
        }
        return queries;
    }

    private void addRecipeToDisplay(Recipe recipe) {
        mainHandler.post(() -> {
            recipeList.add(recipe);
            adapter.notifyItemInserted(recipeList.size() - 1);

            int current = loadedCount.incrementAndGet();
            if (current == totalRecipes) {
                long loadTime = System.currentTimeMillis() - startTime;
                Toast.makeText(this, "Загружено " + totalRecipes + " рецептов за " + (loadTime/1000) + " сек", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatInstructionsFast(String instructions) {
        if (instructions == null || instructions.isEmpty()) {
            return "Инструкция не доступна.";
        }

        // Простое форматирование без разбивки на шаги для скорости
        return instructions.replaceAll("\\. ", ".\n\n");
    }

    private String getSearchQueryForDiet(int dietId) {
        switch (dietId) {
            case 1: return "chicken";
            case 2: return "soup";
            case 3: return "vegetable";
            case 4: return "rice";
            case 5: return "fish";
            case 6: return "salad";
            case 7: return "potato";
            case 8: return "vegetable";
            case 9: return "chicken";
            case 10: return "fish";
            case 11: return "beef";
            case 12: return "pasta";
            case 13: return "soup";
            case 14: return "vegetarian";
            case 15: return "meal";
            default: return "meal";
        }
    }

    private String recipeToJson(Recipe recipe) {
        try {
            JSONObject json = new JSONObject();
            json.put("id", recipe.getId());
            json.put("title", recipe.getTitle());
            json.put("imageUrl", recipe.getImageUrl());
            JSONArray ingredientsArray = new JSONArray();
            for (String ing : recipe.getIngredients()) {
                ingredientsArray.put(ing);
            }
            json.put("ingredients", ingredientsArray);
            json.put("instructions", recipe.getInstructions());
            return json.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private Recipe recipeFromJson(String jsonStr) {
        try {
            JSONObject json = new JSONObject(jsonStr);
            int id = json.getInt("id");
            String title = json.getString("title");
            String imageUrl = json.getString("imageUrl");
            JSONArray ingredientsArray = json.getJSONArray("ingredients");
            List<String> ingredients = new ArrayList<>();
            for (int i = 0; i < ingredientsArray.length(); i++) {
                ingredients.add(ingredientsArray.getString(i));
            }
            String instructions = json.getString("instructions");
            return new Recipe(id, title, imageUrl, ingredients, instructions);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdownNow();
    }
}