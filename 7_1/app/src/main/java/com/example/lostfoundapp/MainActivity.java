package com.example.lostfoundapp;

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

        buttonCreateAdvert.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, CreateAdvertActivity.class)));

        buttonShowAll.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, AdvertListActivity.class)));
    }
}
