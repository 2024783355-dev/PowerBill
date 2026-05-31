package com.Aliesa.electricitybill;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Set title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("ℹ️ About");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Back button
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Make GitHub link clickable
        TextView txtGitHubLink = findViewById(R.id.txtGitHubLink);
        txtGitHubLink.setMovementMethod(LinkMovementMethod.getInstance());

        // Note: To add your real profile photo, replace ic_profile_placeholder
        // with your actual image file in res/drawable or res/mipmap
        ImageView imgProfile = findViewById(R.id.imgProfile);
        // If you have a photo file named "profile_photo.jpg" in res/drawable:
        imgProfile.setImageResource(R.drawable.profile_photo);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}