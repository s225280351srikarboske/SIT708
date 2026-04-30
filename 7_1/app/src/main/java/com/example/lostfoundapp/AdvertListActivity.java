package com.example.lostfoundapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lostfoundapp.data.AppDatabase;
import com.example.lostfoundapp.model.Advert;
import com.example.lostfoundapp.ui.AdvertAdapter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdvertListActivity extends AppCompatActivity implements AdvertAdapter.OnAdvertClickListener {

    private Spinner spinnerFilter;
    private TextView textViewEmpty;
    private AdvertAdapter advertAdapter;
    private AppDatabase database;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_list);

        database = AppDatabase.getInstance(getApplicationContext());
        executorService = Executors.newSingleThreadExecutor();

        spinnerFilter = findViewById(R.id.spinnerFilter);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        RecyclerView recyclerViewAdverts = findViewById(R.id.recyclerViewAdverts);

        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.filter_categories,
                android.R.layout.simple_spinner_item
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        advertAdapter = new AdvertAdapter(this);
        recyclerViewAdverts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewAdverts.setAdapter(advertAdapter);

        spinnerFilter.setOnItemSelectedListener(new SimpleItemSelectedListener() {
            @Override
            public void onItemSelected(String selectedValue) {
                loadAdverts(selectedValue);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAdverts(spinnerFilter.getSelectedItem() == null
                ? getString(R.string.all_categories)
                : spinnerFilter.getSelectedItem().toString());
    }

    private void loadAdverts(String selectedCategory) {
        executorService.execute(() -> {
            List<Advert> adverts;
            if (getString(R.string.all_categories).equals(selectedCategory)) {
                adverts = database.advertDao().getAllAdverts();
            } else {
                adverts = database.advertDao().getAdvertsByCategory(selectedCategory);
            }

            runOnUiThread(() -> {
                advertAdapter.setAdvertList(adverts);
                textViewEmpty.setVisibility(adverts.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    @Override
    public void onAdvertClick(Advert advert) {
        Intent intent = new Intent(this, AdvertDetailsActivity.class);
        intent.putExtra("advert_id", advert.getId());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
