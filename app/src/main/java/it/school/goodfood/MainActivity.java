package it.school.goodfood;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerDiet;
    private Button btnSelect;
    private TextView tvDescription;
    private TextView tvRecommendations;

    private List<DietTable> dietTables;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Простая настройка строки состояния
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(android.R.color.transparent));
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }

        initViews();
        loadDietTables();
        setupSpinner();

        // Устанавливаем слушатель выбора в Spinner
        spinnerDiet.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Обновляем описание и рекомендации при выборе стола
                DietTable selected = dietTables.get(position);
                tvDescription.setText("📋 ОПИСАНИЕ ЗАБОЛЕВАНИЙ:\n\n" + selected.getDescription());
                tvRecommendations.setText("🥗 РЕКОМЕНДАЦИИ ПО ПИТАНИЮ:\n\n" + selected.getRecommendations());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Ничего не делаем
            }
        });

        // Кнопка для перехода к рецептам
        btnSelect.setOnClickListener(v -> {
            int position = spinnerDiet.getSelectedItemPosition();
            DietTable selected = dietTables.get(position);

            // Передаем данные в RecipeActivity
            Intent intent = new Intent(MainActivity.this, RecipeActivity.class);
            intent.putExtra("diet_id", selected.getId());
            intent.putExtra("diet_name", selected.getName());
            intent.putExtra("diet_description", selected.getDescription());
            intent.putExtra("diet_recommendations", selected.getRecommendations());
            startActivity(intent);
        });
    }

    private void initViews() {
        spinnerDiet = findViewById(R.id.spinnerDiet);
        btnSelect = findViewById(R.id.btnSelectDiet);
        tvDescription = findViewById(R.id.tvDescription);
        tvRecommendations = findViewById(R.id.tvRecommendations);
    }

    private void loadDietTables() {
        dietTables = new ArrayList<>();
        dietTables.add(new DietTable(1, "Стол №1",
                "Язвенная болезнь желудка и двенадцатиперстной кишки, острый гастрит",
                "✓ Исключить: острое, жареное, копченое, соленое, маринованное\n" +
                        "✓ Разрешить: паровые и вареные блюда, протертые супы, каши-размазни\n" +
                        "✓ Режим: 5-6 раз в день небольшими порциями\n" +
                        "✓ Температура блюд: теплая (не горячая и не холодная)"));

        dietTables.add(new DietTable(2, "Стол №2",
                "Хронический гастрит с пониженной кислотностью, хронические колиты",
                "✓ Исключить: грубую клетчатку, цельное молоко, острые приправы\n" +
                        "✓ Разрешить: вареное, тушеное, запеченное без корочки\n" +
                        "✓ Рекомендуется: нежирное мясо, рыба, кисломолочные продукты\n" +
                        "✓ Ограничить: свежий хлеб, бобовые, виноград"));

        dietTables.add(new DietTable(3, "Стол №3",
                "Хронические заболевания кишечника с преобладанием запоров",
                "✓ Рекомендуется: овощи, фрукты, цельнозерновые продукты\n" +
                        "✓ Пить: кисломолочные напитки, соки с мякотью, минеральную воду\n" +
                        "✓ Исключить: белый хлеб, крепкий чай, шоколад, кисели\n" +
                        "✓ Добавить: отруби, растительное масло, гречку, овсянку"));

        dietTables.add(new DietTable(4, "Стол №4",
                "Острые заболевания кишечника и хронические колиты в период обострения (при поносах)",
                "✓ Исключить: молоко, свежие овощи и фрукты, специи\n" +
                        "✓ Разрешить: протертые супы, слизистые каши, кисели\n" +
                        "✓ Режим: частое питание малыми порциями (6-7 раз в день)\n" +
                        "✓ Пить: рисовый отвар, черный чай, компот из черники"));

        dietTables.add(new DietTable(5, "Стол №5",
                "Заболевания печени, желчного пузыря и желчевыводящих путей",
                "✓ Исключить: жирное, жареное, копченое, консервы, алкоголь\n" +
                        "✓ Разрешить: вегетарианские супы, нежирное мясо и рыбу\n" +
                        "✓ Рекомендуется: творог, кефир, овсяная и гречневая каши\n" +
                        "✓ Овощи: морковь, свекла, тыква, кабачки (в отварном виде)"));

        dietTables.add(new DietTable(6, "Стол №6",
                "Подагра, мочекаменная болезнь с образованием камней из мочевой кислоты",
                "✓ Исключить: мясные бульоны, субпродукты, бобовые, грибы\n" +
                        "✓ Рекомендуется: молочные продукты, овощи, фрукты\n" +
                        "✓ Пить: щелочная минеральная вода, клюквенный морс\n" +
                        "✓ Ограничить: мясо (до 2 раз в неделю), рыбу, икру"));

        dietTables.add(new DietTable(7, "Стол №7",
                "Острый и хронический нефрит, почечная недостаточность",
                "✓ Ограничить: соль (до 3-5г в день), белок\n" +
                        "✓ Рекомендуется: овощные супы, каши, картофель\n" +
                        "✓ Исключить: консервы, копчености, колбасы, сыры\n" +
                        "✓ Пить: отвар шиповника, соки, некрепкий чай"));

        dietTables.add(new DietTable(8, "Стол №8",
                "Ожирение как основное заболевание или сопутствующее",
                "✓ Низкокалорийная диета (1600-1800 ккал)\n" +
                        "✓ Исключить: сахар, сладости, мучное, жирное\n" +
                        "✓ Рекомендуется: овощи, нежирное мясо, рыба\n" +
                        "✓ Режим: 5-6 раз в день, ужин за 3-4 часа до сна"));

        dietTables.add(new DietTable(9, "Стол №9",
                "Сахарный диабет легкой и средней тяжести",
                "✓ Исключить: сахар, кондитерские изделия, сладкие фрукты\n" +
                        "✓ Рекомендуется: продукты с низким гликемическим индексом\n" +
                        "✓ Режим: дробное питание 5-6 раз в день\n" +
                        "✓ Подсластители: ксилит, сорбит (по назначению врача)"));

        dietTables.add(new DietTable(10, "Стол №10",
                "Заболевания сердечно-сосудистой системы с недостаточностью кровообращения",
                "✓ Ограничить: соль (до 5г), жидкость (1-1.2л)\n" +
                        "✓ Исключить: кофе, крепкий чай, алкоголь, жирное мясо\n" +
                        "✓ Рекомендуется: каши, супы вегетарианские, нежирная рыба\n" +
                        "✓ Обогатить: калий (курага, изюм, картофель), магний"));

        dietTables.add(new DietTable(11, "Стол №11",
                "Туберкулез, истощение организма после тяжелых болезней",
                "✓ Повышенная калорийность (до 3500 ккал)\n" +
                        "✓ Рекомендуется: мясо, рыба, яйца, творог, сливочное масло\n" +
                        "✓ Обязательно: овощи, фрукты, зелень\n" +
                        "✓ Пить: молоко, кефир, отвар шиповника"));

        dietTables.add(new DietTable(12, "Стол №12",
                "Функциональные заболевания нервной системы",
                "✓ Исключить: кофе, крепкий чай, алкоголь, острые блюда\n" +
                        "✓ Рекомендуется: легкая пища, богатая витаминами группы B\n" +
                        "✓ Включить: печень, гречку, овсянку, молочные продукты\n" +
                        "✓ Ограничить: соль, мясные экстрактивные вещества"));

        dietTables.add(new DietTable(13, "Стол №13",
                "Острые инфекционные заболевания (в период лихорадки)",
                "✓ Рекомендуется: жидкие и полужидкие блюда\n" +
                        "✓ Обильное питье: до 2-2.5л в день\n" +
                        "✓ Разрешить: бульоны, кисели, соки, морсы\n" +
                        "✓ Исключить: грубую клетчатку, жареное, жирное"));

        dietTables.add(new DietTable(14, "Стол №14",
                "Мочекаменная болезнь с фосфатурией",
                "✓ Исключить: молочные продукты, яйца, овощи\n" +
                        "✓ Рекомендуется: мясо, рыба, крупы, бобовые\n" +
                        "✓ Пить: кислые соки (клюквенный, брусничный)\n" +
                        "✓ Ограничить: щелочные минеральные воды"));

        dietTables.add(new DietTable(15, "Стол №15",
                "Общий стол (полноценное питание без специальных диет)",
                "✓ Полноценное питание с исключением слишком жирных блюд\n" +
                        "✓ Все продукты в умеренных количествах\n" +
                        "✓ Рекомендуется: разнообразное питание 4-5 раз в день\n" +
                        "✓ Ограничить: алкоголь, острые приправы, консервы"));
    }

    private void setupSpinner() {
        List<String> spinnerItems = new ArrayList<>();
        for (DietTable diet : dietTables) {
            spinnerItems.add(diet.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, spinnerItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDiet.setAdapter(adapter);

        // Устанавливаем первый элемент по умолчанию
        if (dietTables.size() > 0) {
            DietTable first = dietTables.get(0);
            tvDescription.setText("📋 ОПИСАНИЕ ЗАБОЛЕВАНИЙ:\n\n" + first.getDescription());
            tvRecommendations.setText("🥗 РЕКОМЕНДАЦИИ ПО ПИТАНИЮ:\n\n" + first.getRecommendations());
        }
    }

    // Внутренний класс для хранения данных о диетическом столе
    public static class DietTable {
        private int id;
        private String name;
        private String description;
        private String recommendations;

        public DietTable(int id, String name, String description, String recommendations) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.recommendations = recommendations;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getRecommendations() { return recommendations; }
    }
}