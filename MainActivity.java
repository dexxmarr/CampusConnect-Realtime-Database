package com.example.campusconnect;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private SharedPreferences prefs;
    private String currentLink = "hushly.me/yourname";
    private String currentHandle = "yourname";
    private String currentFullName = "Student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences("session", MODE_PRIVATE);

        currentFullName = prefs.getString("user", "Student");
        currentHandle = prefs.getString("handle", "yourname");

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null && currentHandle.equals("yourname")) {
            currentHandle = currentUser.getEmail().split("@")[0];
        }
        currentLink = "hushly.me/" + currentHandle;

        TextView tvUserLink = findViewById(R.id.tvUserLink);
        TextView tvMsg1 = findViewById(R.id.tvMsg1);
        TextView tvMsg2 = findViewById(R.id.tvMsg2);
        TextView tvMsg3 = findViewById(R.id.tvMsg3);

        tvUserLink.setText(currentLink + "          ⧉");

        tvUserLink.setOnClickListener(v -> copyLinkToClipboard());
        findViewById(R.id.btnCopyLink).setOnClickListener(v -> copyLinkToClipboard());
        findViewById(R.id.btnShareCard).setOnClickListener(v -> shareLink());
        findViewById(R.id.btnShareMyLink).setOnClickListener(v -> shareLink());

        findViewById(R.id.msgRow1).setOnClickListener(v -> showMessageDialog(tvMsg1.getText().toString()));
        findViewById(R.id.msgRow2).setOnClickListener(v -> showMessageDialog(tvMsg2.getText().toString()));
        findViewById(R.id.msgRow3).setOnClickListener(v -> showMessageDialog(tvMsg3.getText().toString()));

        findViewById(R.id.ivNotifications).setOnClickListener(v -> openQuickMessageDialog(tvMsg1));
        findViewById(R.id.tabInbox).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DatabaseActivity.class))
        );

        findViewById(R.id.tabProfile).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Hushly Profile")
                        .setMessage("Name: " + currentFullName + "\nUsername: @" + currentHandle + "\nLink: " + currentLink)
                        .setPositiveButton("OK", null)
                        .setNegativeButton("Log out", (d, w) -> performLogout())
                        .show()
        );

        findViewById(R.id.logout).setOnClickListener(v -> performLogout());
    }

    private void openQuickMessageDialog(TextView topMsgView) {
        EditText input = new EditText(this);
        input.setHint("Type an anonymous message...");
        new AlertDialog.Builder(this)
                .setTitle("Send Anonymous Message")
                .setView(input)
                .setPositiveButton("Send", (d, w) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        topMsgView.setText(text);
                        Toast.makeText(this, "Anonymous message received!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showMessageDialog(String messageText) {
        new AlertDialog.Builder(this)
                .setTitle("💌 Anonymous Message")
                .setMessage(messageText)
                .setPositiveButton("Close", null)
                .show();
    }

    private void copyLinkToClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Hushly Link", "https://" + currentLink);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied: " + currentLink, Toast.LENGTH_SHORT).show();
    }

    private void shareLink() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Send me anonymous messages on Hushly! 💌 https://" + currentLink);
        startActivity(Intent.createChooser(shareIntent, "Share my Hushly link"));
    }

    private void performLogout() {
        mAuth.signOut();
        prefs.edit().clear().apply();
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
