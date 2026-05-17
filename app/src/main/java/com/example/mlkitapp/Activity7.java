package com.example.mlkitapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Activity7 extends AppCompatActivity {

    // Data received from Activity6 list item click
    private String firebaseKey, readerText, resultText, imagePath;

    private TextView tvReader, tvResult;
    private ImageView imgDisplay;
    private Button btnEdit, btnDelete, btnCancel;

    // Firebase reference used for delete operations
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_7);

        // Receive all item data passed from Activity6's list item click handler
        firebaseKey = getIntent().getStringExtra("FIREBASE_KEY");
        readerText  = getIntent().getStringExtra("READER");
        resultText  = getIntent().getStringExtra("RESULT");
        imagePath   = getIntent().getStringExtra("IMAGE_PATH");

        tvReader   = findViewById(R.id.tvReader);
        tvResult   = findViewById(R.id.tvResult);
        imgDisplay = findViewById(R.id.imgDisplay);
        btnEdit    = findViewById(R.id.btnEdit);
        btnDelete  = findViewById(R.id.btnDelete);
        btnCancel  = findViewById(R.id.btnCancel);

        tvReader.setText(readerText);
        tvResult.setText(resultText);

        // Load image from local internal storage using the reconstructed absolute path
        if (imagePath != null) {
            Bitmap bmp = BitmapFactory.decodeFile(imagePath);
            if (bmp != null) {
                imgDisplay.setImageBitmap(bmp);
            } else {
                Log.w("Activity7", "Image not found at: " + imagePath);
            }
        }

        dbRef = FirebaseDatabase.getInstance().getReference("Storage");

        btnEdit.setOnClickListener(v -> {
            // Pass IS_NEW=false so Activity5 updates the existing Firebase record
            // rather than creating a new one with a fresh timestamp key
            Intent intent = new Intent(this, Activity5.class);
            intent.putExtra("FIREBASE_KEY", firebaseKey);
            intent.putExtra("MODE",         readerText);
            intent.putExtra("ML_RESULT",    resultText);
            intent.putExtra("IMAGE_PATH",   imagePath);
            intent.putExtra("IS_NEW",       false);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            // removeValue() deletes the entire Firebase record for this item
            dbRef.child(firebaseKey).removeValue()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show();
                    // FLAG_ACTIVITY_CLEAR_TOP returns to the existing Activity6 instance,
                    // preventing multiple Activity6 copies stacking in the back stack
                    Intent intent = new Intent(this, Activity6.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                    Toast.makeText(this, "Delete failed: " + e.getMessage(),
                        Toast.LENGTH_LONG).show()
                );
        });

        btnCancel.setOnClickListener(v -> {
            // Return to the list with no changes — FLAG_ACTIVITY_CLEAR_TOP reuses
            // the existing Activity6 instance rather than creating a new one
            Intent intent = new Intent(this, Activity6.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}