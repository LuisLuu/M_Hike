package com.example.m_hikev2;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etBio;
    private ImageView imgAvatar;
    private String selectedImageUri = "";

    // Image Picker
    private final ActivityResultLauncher<String[]> selectImage = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                        selectedImageUri = uri.toString();
                        imgAvatar.setImageURI(uri);
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Init Views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etBio = findViewById(R.id.etBio);
        imgAvatar = findViewById(R.id.imgAvatar);

        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnSave = findViewById(R.id.btnSaveProfile);
        FloatingActionButton fabCamera = findViewById(R.id.fabChangeAvatar);

        // 2. Load Saved Data
        loadProfile();

        // 3. Listeners
        btnBack.setOnClickListener(v -> finish());

        fabCamera.setOnClickListener(v -> selectImage.launch(new String[]{"image/*"}));

        btnSave.setOnClickListener(v -> {
            saveProfile();
            Toast.makeText(this, "Profile Saved!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void loadProfile() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Load Text
        String email = prefs.getString("username", ""); // This was saved in SignInActivity
        String name = prefs.getString("name", "");
        String bio = prefs.getString("bio", "");

        etEmail.setText(email);
        etName.setText(name);
        etBio.setText(bio);

        // Load Image
        String uriStr = prefs.getString("avatar_uri", "");
        if (!uriStr.isEmpty()) {
            try {
                imgAvatar.setImageURI(Uri.parse(uriStr));
                selectedImageUri = uriStr;
            } catch (Exception e) {
                imgAvatar.setImageResource(R.mipmap.ic_launcher_round);
            }
        }
    }

    private void saveProfile() {
        SharedPreferences.Editor editor = getSharedPreferences("UserPrefs", MODE_PRIVATE).edit();
        editor.putString("name", etName.getText().toString().trim());
        editor.putString("username", etEmail.getText().toString().trim()); // Update email too
        editor.putString("bio", etBio.getText().toString().trim());
        editor.putString("avatar_uri", selectedImageUri);
        editor.apply();
    }
}