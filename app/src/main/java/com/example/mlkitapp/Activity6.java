package com.example.mlkitapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class Activity6 extends AppCompatActivity {

    private ListView listView;
    private Button btnAdd;
    private List<ImageItem> itemList;
    private ImageListAdapter adapter;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_6);

        listView = findViewById(R.id.listView);
        btnAdd   = findViewById(R.id.btnAdd);

        itemList = new ArrayList<>();
        adapter  = new ImageListAdapter(this, itemList);
        listView.setAdapter(adapter);

        // Firebase reference to the root "Storage" node where all analyses are saved
        dbRef = FirebaseDatabase.getInstance().getReference("Storage");

        loadFromFirebase();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            ImageItem item = itemList.get(position);
            // Reconstruct the image path from the filename field stored in Firebase
            String imgPath = getFilesDir().getAbsolutePath()
                + "/" + item.getFilename() + ".jpg";

            Intent intent = new Intent(this, Activity7.class);
            intent.putExtra("FIREBASE_KEY", item.getKey());
            intent.putExtra("READER",       item.getReader());
            intent.putExtra("RESULT",       item.getText());
            intent.putExtra("IMAGE_PATH",   imgPath);
            intent.putExtra("IS_NEW",       false);
            startActivity(intent);
        });

        // Add button returns to MainActivity so the user can start a new analysis
        btnAdd.setOnClickListener(v ->
            startActivity(new Intent(this, MainActivity.class))
        );
    }

    private void loadFromFirebase() {
        // addValueEventListener fires once on load and again on any remote data change.
        // This keeps the list in sync if the database is modified by another session.
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                // Clear before repopulating to prevent duplicate entries on each update
                itemList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    String key      = child.getKey();
                    String filename = child.child("filename").getValue(String.class);
                    String reader   = child.child("reader").getValue(String.class);
                    String text     = child.child("text").getValue(String.class);
                    itemList.add(new ImageItem(key, filename, reader, text));
                }
                // Notify adapter so ListView redraws with the updated data
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Activity6", "Firebase load failed: " + error.getMessage());
                Toast.makeText(Activity6.this,
                    "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The ValueEventListener handles real-time updates, but notifyDataSetChanged
        // ensures the UI redraws immediately when returning from Activity5 or Activity7
        adapter.notifyDataSetChanged();
    }
}