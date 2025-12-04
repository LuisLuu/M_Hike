package com.example.m_hikev2; // Ensure this matches your folder

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.m_hikev2.database.DatabaseHelper;
import java.util.List;
import java.util.ArrayList;

public class ViewHikesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private ImageButton btnBack;
    private EditText etSearch;

    private HikeAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Hike> hikeList;
    private android.widget.LinearLayout catAnimals, catCamp, catWater, catFish;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_hikes); // Make sure you have this XML!

        // 1. Initialize Views
        recyclerView = findViewById(R.id.recyclerViewHikes);
        fabAdd = findViewById(R.id.fabAddHike);
        etSearch = findViewById(R.id.etSearch);
        btnBack = findViewById(R.id.btnBack); // Only if you put a back button in the XML

        // 2. Initialize Database
        dbHelper = new DatabaseHelper(this);
        hikeList = new ArrayList<>();

        // 3. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new HikeAdapter(this, hikeList, new HikeAdapter.OnHikeClickListener() {
            @Override
            public void onHikeClick(Hike hike) {
                // Open Detail Screen
                Intent intent = new Intent(ViewHikesActivity.this, HikeDetailActivity.class);
                intent.putExtra("HIKE_ID", hike.getId());
                startActivity(intent);
            }
        });
        recyclerView.setAdapter(adapter);

        // 4. Button Listeners
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(ViewHikesActivity.this, CreateHikeActivity.class);
            startActivity(intent);
        });

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // 5. Search Logic
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.updateData(dbHelper.searchHikes(s.toString()));
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Link the button
        ImageButton btnDeleteAll = findViewById(R.id.btnDeleteAll);

        // Listener
        btnDeleteAll.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Reset Database?")
                    .setMessage("This will delete ALL hikes and observations. This cannot be undone.")
                    .setPositiveButton("Delete All", (dialog, which) -> {
                        dbHelper.deleteAllHikes();
                        loadHikes(); // Refresh the list (it will be empty now)
                        android.widget.Toast.makeText(this, "Database Reset", android.widget.Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // 2. Link Views
        catAnimals = findViewById(R.id.catAnimals);
        catCamp = findViewById(R.id.catCamp);
        catWater = findViewById(R.id.catWater);
        catFish = findViewById(R.id.catFish);

        // 3. Set Listeners
        catAnimals.setOnClickListener(v -> filterList("Animals"));
        catCamp.setOnClickListener(v -> filterList("Camp fires"));
        catWater.setOnClickListener(v -> filterList("Water"));
        catFish.setOnClickListener(v -> filterList("Fishing"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload list when returning from Create/Detail screen
        if (etSearch.getText().toString().isEmpty()) {
            loadHikes();
        }
    }

    private void loadHikes() {
        hikeList.clear();
        hikeList.addAll(dbHelper.getAllHikes());
        adapter.notifyDataSetChanged();
    }

    // --- HELPER METHOD ---
    private void filterList(String category) {
        List<Hike> filteredList = dbHelper.filterHikesByCategory(category);

        if (filteredList.isEmpty()) {
            android.widget.Toast.makeText(this, "No hikes found for " + category, android.widget.Toast.LENGTH_SHORT).show();
        }

        adapter.updateData(filteredList);
    }
}