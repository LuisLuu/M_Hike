package com.example.m_hikev2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import java.util.Calendar;
import android.app.DatePickerDialog;

import com.example.m_hikev2.database.DatabaseHelper;

public class CreateHikeActivity extends AppCompatActivity {

    private EditText inputName, inputLocation, inputDuration, inputLength, inputDescription;
    // REMOVED: btnDraft from here
    private Button btnDate, btnSave, btnImage;
    private ImageButton btnBack;
    private RatingBar ratingDifficulty;
    private RadioGroup radioGroupParking, radioGroupDog;
    private CheckBox checkSignal, checkFishing, checkStream;
    private TextView titleHeader;

    private DatabaseHelper dbHelper;
    private long hikeId = -1;
    private boolean isEditMode = false;

    private String selectedImageUri = "";

    // --- SECURE GALLERY LAUNCHER ---
    private final ActivityResultLauncher<String[]> selectImage = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }
                    selectedImageUri = uri.toString();
                    btnImage.setText("✓ Photo Selected");
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_hike);

        dbHelper = new DatabaseHelper(this);

        inputName = findViewById(R.id.inputName);
        inputLocation = findViewById(R.id.inputLocation);

        // Ensure this ID matches your XML (etLength vs inputDuration)
        inputDuration = findViewById(R.id.etLength);

        inputLength = findViewById(R.id.inputLength);
        inputDescription = findViewById(R.id.inputDescription);
        titleHeader = findViewById(R.id.titleHeader);

        btnDate = findViewById(R.id.btnDate);
        btnSave = findViewById(R.id.btnSave);
        // REMOVED: btnDraft findViewByID
        btnImage = findViewById(R.id.btnImage);
        btnBack = findViewById(R.id.btnBack);

        ratingDifficulty = findViewById(R.id.ratingDifficulty);
        radioGroupParking = findViewById(R.id.radioGroupParking);
        radioGroupDog = findViewById(R.id.radioGroupDog);

        checkSignal = findViewById(R.id.checkSignal);
        checkFishing = findViewById(R.id.checkFishing);
        checkStream = findViewById(R.id.checkStream);

        if (getIntent().hasExtra("HIKE_ID")) {
            hikeId = getIntent().getLongExtra("HIKE_ID", -1);
            if (hikeId != -1) {
                isEditMode = true;
                setupEditMode();
            }
        }

        setupDatePicker();
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveHike());

        // REMOVED: btnDraft listener

        btnImage.setOnClickListener(v -> selectImage.launch(new String[]{"image/*"}));
    }

    private void setupEditMode() {
        titleHeader.setText("Edit Hike Details");
        btnSave.setText("Update Hike");

        Hike hike = dbHelper.getHike(hikeId);

        if (hike != null) {
            inputName.setText(hike.getName());
            inputLocation.setText(hike.getLocation());
            btnDate.setText(hike.getDate());
            inputLength.setText(String.valueOf(hike.getLength()));
            ratingDifficulty.setRating(hike.getRating());

            if ("Yes".equals(hike.getParking())) radioGroupParking.check(R.id.radioYes);
            else radioGroupParking.check(R.id.radioNo);

            checkSignal.setChecked("Yes".equals(hike.getSignal()));
            checkFishing.setChecked("Yes".equals(hike.getFishing()));
            checkStream.setChecked("Yes".equals(hike.getStream()));

            if ("Low".equals(hike.getAnimals())) radioGroupDog.check(R.id.radioDogLow);
            else if ("Med".equals(hike.getAnimals())) radioGroupDog.check(R.id.radioDogMed);
            else if ("High".equals(hike.getAnimals())) radioGroupDog.check(R.id.radioDogHigh);

            selectedImageUri = hike.getImageUri();
            if (selectedImageUri != null && !selectedImageUri.isEmpty()) {
                btnImage.setText("✓ Photo Saved");
            }

            // Logic to separate Duration from Description
            String fullData = hike.getDescription();
            if (fullData != null && fullData.startsWith("Duration: ")) {
                int newlineIndex = fullData.indexOf("\n");
                if (newlineIndex != -1) {
                    inputDuration.setText(fullData.substring(10, newlineIndex));
                    inputDescription.setText(fullData.substring(newlineIndex + 1));
                } else {
                    inputDuration.setText(fullData.replace("Duration: ", ""));
                }
            } else {
                inputDescription.setText(fullData);
            }
        }
    }

    private void setupDatePicker() {
        btnDate.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    CreateHikeActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        btnDate.setText(date);
                    }, year, month, day);
            datePickerDialog.show();
        });
    }

    private void saveHike() {
        String name = inputName.getText().toString().trim();
        String location = inputLocation.getText().toString().trim();
        String lengthStr = inputLength.getText().toString().trim();
        String date = btnDate.getText().toString().trim();
        String duration = inputDuration.getText().toString().trim();
        String rawDesc = inputDescription.getText().toString().trim();

        // Combine Duration and Description
        String combinedDescription = "Duration: " + duration + "\n" + rawDesc;

        String parkingStatus = "No";
        if (radioGroupParking.getCheckedRadioButtonId() == R.id.radioYes) parkingStatus = "Yes";

        int rating = (int) ratingDifficulty.getRating();
        String difficultyLabel = (rating <= 2) ? "Easy" : (rating == 3) ? "Medium" : "Hard";

        String signalStatus = checkSignal.isChecked() ? "Yes" : "No";
        String fishingStatus = checkFishing.isChecked() ? "Yes" : "No";
        String streamStatus = checkStream.isChecked() ? "Yes" : "No";

        String animalsStatus = "N/A";
        int selectedAnimalId = radioGroupDog.getCheckedRadioButtonId();
        if (selectedAnimalId == R.id.radioDogLow) animalsStatus = "Low";
        else if (selectedAnimalId == R.id.radioDogMed) animalsStatus = "Med";
        else if (selectedAnimalId == R.id.radioDogHigh) animalsStatus = "High";

        if (name.isEmpty() || location.isEmpty() || lengthStr.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- NOTE: This keeps Length as a NUMBER (Double) ---
        // If you changed Hike.java to use String length, change this block.
        double length = 0.0;
        try {
            length = Double.parseDouble(lengthStr);
        } catch (NumberFormatException e) {
            inputLength.setError("Invalid number");
            return;
        }

        Hike hike = new Hike(name, location, date, parkingStatus, length,
                difficultyLabel, combinedDescription, rating,
                signalStatus, fishingStatus, animalsStatus, streamStatus, selectedImageUri);

        if (isEditMode) {
            hike.setId(hikeId);
            if (dbHelper.updateHike(hike) > 0) {
                Toast.makeText(this, "Hike Updated!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_LONG).show();
            }
        } else {
            if (dbHelper.insertHike(hike) > 0) {
                Toast.makeText(this, "Hike Logged!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Save Failed", Toast.LENGTH_LONG).show();
            }
        }
    }
}