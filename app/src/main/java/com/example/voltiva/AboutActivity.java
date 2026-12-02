package com.example.voltiva;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private TextView textWebsite;
    private Button buttonBackAbout;

    // GitHub repository link
    private final String websiteUrl =
            "https://github.com/alyanatasha137/VOLTIVA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_about);

        // Connect XML components
        textWebsite = findViewById(R.id.textWebsite);
        buttonBackAbout = findViewById(R.id.buttonBackAbout);

        // Open GitHub website
        textWebsite.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(websiteUrl)
            );

            startActivity(intent);
        });

        // Back button function
        buttonBackAbout.setOnClickListener(v -> finish());
    }
}

