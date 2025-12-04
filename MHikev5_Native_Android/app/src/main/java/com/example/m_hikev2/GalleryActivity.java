package com.example.m_hikev2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.ImageButton;
import com.example.m_hikev2.database.DatabaseHelper;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        ImageButton btnClose = findViewById(R.id.btnCloseGallery);
        RecyclerView recyclerView = findViewById(R.id.recyclerGallery);

        // Close Logic
        btnClose.setOnClickListener(v -> finish());

        // Database Logic
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<String> images = dbHelper.getAllImageUris();

        // Setup Grid (3 Columns)
        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        recyclerView.setAdapter(new GalleryAdapter(this, images));
    }
}