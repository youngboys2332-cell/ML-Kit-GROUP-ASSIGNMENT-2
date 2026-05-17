package com.example.mlkitapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // View references — each ImageView acts as a large styled button for one reader mode
    private ImageView imgBarcode, imgContent, imgText;
    private Button btnListAnalysed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Find all views by their IDs defined in activity_main.xml
        imgBarcode      = findViewById(R.id.imgBarcode);
        imgContent      = findViewById(R.id.imgContent);
        imgText         = findViewById(R.id.imgText);
        btnListAnalysed = findViewById(R.id.btnListAnalysed);

        // Each image acts as a large styled button.
        // We pass MODE so Activity2 knows which ML Kit SDK to run.
        // We pass IMAGE_RES so Activity2 can display the matching placeholder image
        // before the user picks their own photo.
        imgBarcode.setOnClickListener(v -> {
            Intent intent = new Intent(this, Activity2.class);
            intent.putExtra("MODE", "barcode");
            intent.putExtra("IMAGE_RES", R.drawable.barcode_image);
            startActivity(intent);
        });

        imgContent.setOnClickListener(v -> {
            Intent intent = new Intent(this, Activity2.class);
            intent.putExtra("MODE", "content");
            intent.putExtra("IMAGE_RES", R.drawable.content_image);
            startActivity(intent);
        });

        imgText.setOnClickListener(v -> {
            Intent intent = new Intent(this, Activity2.class);
            intent.putExtra("MODE", "text");
            intent.putExtra("IMAGE_RES", R.drawable.text_image);
            startActivity(intent);
        });

        // Opens the saved analyses list screen
        btnListAnalysed.setOnClickListener(v ->
            startActivity(new Intent(this, Activity6.class))
        );
    }
}