package com.example.campusconnect;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DatabaseActivity extends AppCompatActivity {

    private EditText etInput1, etInput2;
    private Button btnSubmit, btnView;
    private ListView listViewEntries;

    private DatabaseReference databaseRef;
    private ArrayList<String> entryList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database);

        etInput1 = findViewById(R.id.etInput1);
        etInput2 = findViewById(R.id.etInput2);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnView = findViewById(R.id.btnView);
        listViewEntries = findViewById(R.id.listViewEntries);

        // Replace with your CampusConnect Realtime Database URL from Firebase Console
        databaseRef = FirebaseDatabase.getInstance("https://campusconnect-ngl-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("SavedEntries");

        entryList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, entryList);
        listViewEntries.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> saveRecord());
        btnView.setOnClickListener(v -> loadRecords());
    }

    private void saveRecord() {
        String text1 = etInput1.getText().toString().trim();
        String text2 = etInput2.getText().toString().trim();

        // Check that neither field is empty
        if (TextUtils.isEmpty(text1) || TextUtils.isEmpty(text2)) {
            Toast.makeText(this, "Please fill in both fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save entered values as a new record in Firebase
        String recordId = databaseRef.push().getKey();
        if (recordId != null) {
            Map<String, String> entryData = new HashMap<>();
            entryData.put("text1", text1);
            entryData.put("text2", text2);

            databaseRef.child(recordId).setValue(entryData)
                    .addOnSuccessListener(unused -> {
                        etInput1.setText("");
                        etInput2.setText("");
                        Toast.makeText(DatabaseActivity.this, "Record saved successfully!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(DatabaseActivity.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void loadRecords() {
        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                entryList.clear();

                if (!snapshot.exists()) {
                    adapter.notifyDataSetChanged();
                    Toast.makeText(DatabaseActivity.this, "No saved records found.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Display each record as a row in the ListView
                for (DataSnapshot recordSnapshot : snapshot.getChildren()) {
                    String val1 = recordSnapshot.child("text1").getValue(String.class);
                    String val2 = recordSnapshot.child("text2").getValue(String.class);

                    if (val1 != null && val2 != null) {
                        entryList.add(val1 + "\n" + val2);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DatabaseActivity.this, "Failed to load records: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
