package com.example.m_hikev2;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.m_hikev2.database.DatabaseHelper;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ImageView imgFeatured;
    private TextView tvFeaturedTitle, tvFeaturedLength, tvFeaturedLocation, tvFeaturedDifficulty;
    private LocationManager locationManager;
    private Uri photoUri;

    // 1. Camera Launcher
    private final ActivityResultLauncher<Uri> takePicture = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    showCaptureResult();
                }
            }
    );

    // 2. Permission Launcher
    private final ActivityResultLauncher<String[]> requestPermissions = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                Boolean cameraGranted = result.getOrDefault(Manifest.permission.CAMERA, false);
                if (cameraGranted != null && cameraGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        CardView cardSearch = findViewById(R.id.cardSearch);
        FloatingActionButton fabCreate = findViewById(R.id.fabAddHike);
        Button btnViewHikes = findViewById(R.id.btnViewHikes);
        CardView cardFeatured = findViewById(R.id.cardFeatured);

        imgFeatured = findViewById(R.id.imgFeatured);
        tvFeaturedTitle = findViewById(R.id.tvFeaturedTitle);
        tvFeaturedLength = findViewById(R.id.tvFeaturedLength);
        tvFeaturedLocation = findViewById(R.id.tvFeaturedLocation);
        tvFeaturedDifficulty = findViewById(R.id.tvFeaturedDifficulty);

        btnViewHikes.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ViewHikesActivity.class)));
        cardSearch.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ViewHikesActivity.class)));
        fabCreate.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CreateHikeActivity.class)));

        cardFeatured.setOnClickListener(v -> {
            List<Hike> hikes = dbHelper.getAllHikes();
            if (!hikes.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, HikeDetailActivity.class);
                intent.putExtra("HIKE_ID", hikes.get(0).getId());
                startActivity(intent);
            }
        });

        findViewById(R.id.navViewAll).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ViewHikesActivity.class))
        );

        findViewById(R.id.navCapture).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                requestPermissions.launch(new String[]{Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION});
            }
        });

        findViewById(R.id.navProfile).setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));

        findViewById(R.id.navGallery).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, GalleryActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateFeaturedHike();
    }

    private void launchCamera() {
        try {
            File photoFile = createImageFile();
            photoUri = FileProvider.getUriForFile(this, "com.example.m_hikev2.fileprovider", photoFile);
            takePicture.launch(photoUri);
        } catch (IOException ex) {
            Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void showCaptureResult() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_quick_capture, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        ImageView imgPreview = dialogView.findViewById(R.id.imgCapturePreview);
        TextView tvData = dialogView.findViewById(R.id.tvCaptureData);
        Button btnClose = dialogView.findViewById(R.id.btnCloseDialog);
        // Link the EditText (Ensure this ID exists in your dialog_quick_capture.xml!)
        EditText etName = dialogView.findViewById(R.id.etCaptureName);

        imgPreview.setImageURI(photoUri);

        String currentTime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String locString = "GPS: N/A";

        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                Location loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (loc == null) loc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (loc != null) {
                    locString = String.format(Locale.getDefault(), "Lat: %.4f, Long: %.4f", loc.getLatitude(), loc.getLongitude());
                }
            }
        } catch (Exception e) { e.printStackTrace(); }

        tvData.setText("Captured at: " + currentTime + "\n" + locString);

        // Variables for Lambda
        String finalLocString = locString;
        String finalTime = currentTime;

        // --- SINGLE CLEAN LISTENER ---
        btnClose.setOnClickListener(v -> {
            // 1. Get the text the user typed
            String userHikeName = "";
            if (etName != null) {
                userHikeName = etName.getText().toString().trim();
            }

            // 2. Pass it to the save function
            saveQuickCapture(userHikeName, finalTime, finalLocString);

            dialog.dismiss();
            updateFeaturedHike();
        });

        dialog.show();
    }

    private void saveQuickCapture(String name, String date, String location) {
        String finalName = (name.isEmpty()) ? "Quick Capture" : name;

        // NOTE: I changed length to 0.0 (Double) to be safe.
        // If you changed Hike.java to use String length, change this back to "0.0".
        Hike hike = new Hike(
                finalName,
                location,
                date,
                "Yes",
                0.0,
                "Easy",
                "Captured via Quick Camera Mode",
                5,
                "Yes", "Yes", "N/A", "N/A",
                photoUri.toString()
        );

        long id = dbHelper.insertHike(hike);
        if (id > 0) Toast.makeText(this, "Saved to Gallery!", Toast.LENGTH_SHORT).show();
    }

    private void updateFeaturedHike() {
        List<Hike> hikes = dbHelper.getAllHikes();
        if (!hikes.isEmpty()) {
            Hike recent = hikes.get(0);
            tvFeaturedTitle.setText(recent.getName());
            tvFeaturedLength.setText(recent.getLength() + " Km");
            tvFeaturedLocation.setText(recent.getLocation());
            tvFeaturedDifficulty.setText(recent.getDifficulty());
            String imageUri = recent.getImageUri();
            if (imageUri != null && !imageUri.isEmpty()) {
                try {
                    imgFeatured.setImageURI(Uri.parse(imageUri));
                    imgFeatured.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } catch (Exception e) { imgFeatured.setImageResource(R.drawable.home_background); }
            } else {
                imgFeatured.setImageResource(R.drawable.home_background);
            }
        } else {
            tvFeaturedTitle.setText("Start your first hike!");
            tvFeaturedLength.setText("");
            tvFeaturedLocation.setText("");
            tvFeaturedDifficulty.setText("");
            imgFeatured.setImageResource(R.drawable.home_background);
        }
    }
}