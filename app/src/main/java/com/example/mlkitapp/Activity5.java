package com.example.mlkitapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;

public class Activity5 extends AppCompatActivity {

    // Intent extras received from Activity2 (IS_NEW=true) or Activity7 (IS_NEW=false)
    private String readerMode;   // Reader name — pre-fills etReader
    private String mlResult;     // ML Kit result — pre-fills etResult
    private String imagePath;    // Local image path — used to display the image
    private String firebaseKey;  // Firebase child key — only used when IS_NEW=false
    private boolean isNew;       // Controls whether we create or update in Firebase

    private EditText etReader, etResult;
    private ImageView imgDisplay;
    private Button btnSave;

    // Firebase reference — all records live under the "Storage" node
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_5);

        // Extract all data passed from the previous activity
        readerMode  = getIntent().getStringExtra("MODE");
        mlResult    = getIntent().getStringExtra("ML_RESULT");
        imagePath   = getIntent().getStringExtra("IMAGE_PATH");
        isNew       = getIntent().getBooleanExtra("IS_NEW", true);
        firebaseKey = getIntent().getStringExtra("FIREBASE_KEY");

        etReader   = findViewById(R.id.etReader);
        etResult   = findViewById(R.id.etResult);
        imgDisplay = findViewById(R.id.imgDisplay);
        btnSave    = findViewById(R.id.btnSave);

        // Pre-fill text fields so the user can see and edit the current values
        etReader.setText(readerMode);
        etResult.setText(mlResult);

        // Load and display the image from its local file path
        if (imagePath != null) {
            Bitmap bmp = BitmapFactory.decodeFile(imagePath);
            if (bmp != null) {
                imgDisplay.setImageBitmap(bmp);
            } else {
                Log.w("Activity5", "Could not decode image at: " + imagePath);
            }
        }

        dbRef = FirebaseDatabase.getInstance().getReference("Storage");

        btnSave.setOnClickListener(v -> saveData());
    }

    private void saveData() {
        String updatedReader = etReader.getText().toString().trim();
        String updatedResult = etResult.getText().toString().trim();

        if (updatedReader.isEmpty() || updatedResult.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isNew) {
            saveNewItem(updatedReader, updatedResult);
        } else {
            updateExistingItem(updatedReader, updatedResult);
        }
    }

    private void saveNewItem(String reader, String result) {
        // Use a timestamp as both the Firebase child key and the image filename.
        // This permanently links the Firebase record to the correct .jpg file on device.
        String timestamp = String.valueOf(System.currentTimeMillis());

        // Copy the captured image to internal storage with the timestamp filename
        // so Activity6/7 can locate it later using the filename field from Firebase
        if (imagePath != null) {
            Bitmap bmp = BitmapFactory.decodeFile(imagePath);
            if (bmp != null) {
                File destFile = new File(getFilesDir(), timestamp + ".jpg");
                try (FileOutputStream fos = new FileOutputStream(destFile)) {
                    bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                    fos.flush();
                } catch (IOException e) {
                    Log.e("Activity5", "Failed to save image copy", e);
                }
            }
        }

        HashMap<String, Object> data = new HashMap<>();
        data.put("filename", timestamp);
        data.put("reader",   reader);
        data.put("text",     result);

        // Save as a new child under "Storage/{timestamp}"
        dbRef.child(timestamp).setValue(data)
            .addOnSuccessListener(unused -> {
                Toast.makeText(this, "Saved successfully", Toast.LENGTH_SHORT).show();
                // Navigate to list view and clear back stack so pressing Back
                // does not return the user to this edit screen
                Intent intent = new Intent(this, Activity6.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Save failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show()
            );
    }

    private void updateExistingItem(String reader, String result) {
        // Only update the editable text fields — the image file on device stays unchanged.
        // We do NOT re-save the image because the original file is still valid.
        dbRef.child(firebaseKey).child("reader").setValue(reader);
        dbRef.child(firebaseKey).child("text").setValue(result)
            .addOnSuccessListener(unused -> {
                Toast.makeText(this, "Updated successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, Activity6.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            })
            .addOnFailureListener(e ->
                Toast.makeText(this, "Update failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show()
            );
    }
}