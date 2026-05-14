package com.example.a9_1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button buttonCreateAdvert = findViewById(R.id.buttonCreateAdvert);
        Button buttonShowAll = findViewById(R.id.buttonShowAll);
        Button buttonShowMap = findViewById(R.id.buttonShowMap);

        buttonCreateAdvert.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CreateAdvertActivity.class);
            startActivity(intent);
        });

        buttonShowAll.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdvertListActivity.class);
            startActivity(intent);
        });

        buttonShowMap.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MapActivity.class);
            startActivity(intent);
        });
    }
}