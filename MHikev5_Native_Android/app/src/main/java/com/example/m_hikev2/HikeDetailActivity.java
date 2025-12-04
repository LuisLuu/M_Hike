package com.example.m_hikev2;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import com.google.android.material.textfield.TextInputEditText;

import com.example.m_hikev2.database.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class HikeDetailActivity extends AppCompatActivity {

    // UI Elements
    private TextView title, date, location, duration, length, parking, signal, fishing, description;
    private TextView animals, stream;
    private RatingBar rating;
    private ImageButton btnBack;
    private Button btnEdit, btnDelete, btnAddObservation;
    private android.widget.ImageView imgDetailMain;

    private RecyclerView recyclerObservations;
    private ObservationAdapter obsAdapter;
    private List<Observation> observationList;

    private DatabaseHelper dbHelper;
    private long hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail); // Ensure XML exists

        dbHelper = new DatabaseHelper(this);

        Intent intent = getIntent();
        hikeId = intent.getLongExtra("HIKE_ID", -1);

        initViews();

        // Setup Observations
        observationList = new ArrayList<>();
        recyclerObservations.setLayoutManager(new LinearLayoutManager(this));
        obsAdapter = new ObservationAdapter(this, observationList, new ObservationAdapter.OnObservationActionListener() {
            @Override
            public void onEdit(Observation observation) {
                Toast.makeText(HikeDetailActivity.this, "Edit coming soon", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDelete(Observation observation) {
                deleteObservation(observation);
            }
        });
        recyclerObservations.setAdapter(obsAdapter);

        loadHikeData();
        loadObservations();

        btnBack.setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> confirmDeleteHike());
        btnAddObservation.setOnClickListener(v -> showAddObservationDialog());

        btnEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(HikeDetailActivity.this, CreateHikeActivity.class);
            editIntent.putExtra("HIKE_ID", hikeId);
            startActivity(editIntent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeData();
    }

    private void initViews() {
        title = findViewById(R.id.detailTitle);
        date = findViewById(R.id.detailDate);
        location = findViewById(R.id.detailLocation);
        duration = findViewById(R.id.detailDuration);
        length = findViewById(R.id.detailLength);
        parking = findViewById(R.id.detailParking);
        signal = findViewById(R.id.detailSignal);
        fishing = findViewById(R.id.detailFishing);
        description = findViewById(R.id.detailDescription);
        rating = findViewById(R.id.detailRating);

        animals = findViewById(R.id.detailAnimals);
        stream = findViewById(R.id.detailStream);

        btnBack = findViewById(R.id.btnDetailBack);
        btnDelete = findViewById(R.id.btnDeleteHike);
        btnEdit = findViewById(R.id.btnEditHike);
        btnAddObservation = findViewById(R.id.btnAddObservation);
        recyclerObservations = findViewById(R.id.recyclerObservations);

        // Image View - Ensure this ID matches your XML!
        imgDetailMain = findViewById(R.id.imgDetailMain);
    }

    private void loadHikeData() {
        Hike hike = dbHelper.getHike(hikeId);

        if (hike != null) {
            title.setText(hike.getName());
            date.setText(hike.getDate());
            location.setText(hike.getLocation());
            length.setText(hike.getLength() + " km");
            parking.setText(hike.getParking());
            signal.setText(hike.getSignal());
            fishing.setText(hike.getFishing());
            rating.setRating(hike.getRating());

            animals.setText(hike.getAnimals());
            stream.setText(hike.getStream());

            // Description/Duration Logic
            String fullData = hike.getDescription();
            if (fullData != null && fullData.startsWith("Duration: ")) {
                int newlineIndex = fullData.indexOf("\n");
                if (newlineIndex != -1) {
                    duration.setText(fullData.substring(10, newlineIndex));
                    description.setText(fullData.substring(newlineIndex + 1));
                } else {
                    duration.setText(fullData.replace("Duration: ", ""));
                    description.setText("");
                }
            } else {
                description.setText(fullData);
                duration.setText("---");
            }

            // Image Loading
            String imageUri = hike.getImageUri();
            if (imageUri != null && !imageUri.isEmpty()) {
                try {
                    imgDetailMain.setImageURI(android.net.Uri.parse(imageUri));
                    imgDetailMain.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                } catch (Exception e) { e.printStackTrace(); }
            }
        }
    }

    private void loadObservations() {
        List<Observation> newObs = dbHelper.getObservations(hikeId);
        observationList.clear();
        observationList.addAll(newObs);
        obsAdapter.notifyDataSetChanged();
    }

    private void showAddObservationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_observation, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText etName = dialogView.findViewById(R.id.etObsName);
        TextInputEditText etTime = dialogView.findViewById(R.id.etObsTime);
        TextInputEditText etComment = dialogView.findViewById(R.id.etObsComment);
        Button btnSave = dialogView.findViewById(R.id.btnSaveObs);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelObs);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String comment = etComment.getText().toString().trim();

            if (name.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Required", Toast.LENGTH_SHORT).show();
                return;
            }

            Observation obs = new Observation(hikeId, name, time, comment);
            dbHelper.insertObservation(obs);
            loadObservations();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void confirmDeleteHike() {
        new AlertDialog.Builder(this).setTitle("Delete?").setPositiveButton("Yes", (dialog, which) -> {
            dbHelper.deleteHike(hikeId);
            finish();
        }).setNegativeButton("No", null).show();
    }

    private void deleteObservation(Observation obs) {
        new AlertDialog.Builder(this).setTitle("Delete Obs?").setPositiveButton("Yes", (dialog, which) -> {
            dbHelper.deleteObservation(obs.getId());
            loadObservations();
        }).setNegativeButton("No", null).show();
    }
}