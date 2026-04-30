package com.example.lostfoundapp;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lostfoundapp.data.AppDatabase;
import com.example.lostfoundapp.model.Advert;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdvertDetailsActivity extends AppCompatActivity {

    private AppDatabase database;
    private ExecutorService executorService;
    private Advert currentAdvert;

    private ImageView imageViewDetails;
    private TextView textViewName;
    private TextView textViewType;
    private TextView textViewCategory;
    private TextView textViewPhone;
    private TextView textViewLocation;
    private TextView textViewItemDate;
    private TextView textViewPostedTimestamp;
    private TextView textViewDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_details);

        database = AppDatabase.getInstance(getApplicationContext());
        executorService = Executors.newSingleThreadExecutor();

        imageViewDetails = findViewById(R.id.imageViewDetails);
        textViewName = findViewById(R.id.textViewName);
        textViewType = findViewById(R.id.textViewType);
        textViewCategory = findViewById(R.id.textViewCategory);
        textViewPhone = findViewById(R.id.textViewPhone);
        textViewLocation = findViewById(R.id.textViewLocation);
        textViewItemDate = findViewById(R.id.textViewItemDate);
        textViewPostedTimestamp = findViewById(R.id.textViewPostedTimestamp);
        textViewDescription = findViewById(R.id.textViewDescription);
        Button buttonRemoveAdvert = findViewById(R.id.buttonRemoveAdvert);

        int advertId = getIntent().getIntExtra("advert_id", -1);
        if (advertId == -1) {
            finish();
            return;
        }

        buttonRemoveAdvert.setOnClickListener(view -> removeAdvert());
        loadAdvert(advertId);
    }

    private void loadAdvert(int advertId) {
        executorService.execute(() -> {
            currentAdvert = database.advertDao().getAdvertById(advertId);
            runOnUiThread(() -> {
                if (currentAdvert == null) {
                    finish();
                    return;
                }
                bindAdvert(currentAdvert);
            });
        });
    }

    private void bindAdvert(Advert advert) {
        textViewName.setText(advert.getName());
        textViewType.setText(getString(R.string.advert_type) + ": " + advert.getAdvertType());
        textViewCategory.setText(getString(R.string.category) + ": " + advert.getCategory());
        textViewPhone.setText(getString(R.string.phone) + ": " + advert.getPhone());
        textViewLocation.setText(getString(R.string.location) + ": " + advert.getLocation());
        textViewItemDate.setText(getString(R.string.item_date) + ": " + advert.getItemDate());
        textViewPostedTimestamp.setText(getString(R.string.posted_on) + ": " + advert.getPostedTimestamp());
        textViewDescription.setText(getString(R.string.description) + ": " + advert.getDescription());

        try {
            imageViewDetails.setImageURI(Uri.parse(advert.getImageUri()));
        } catch (Exception exception) {
            imageViewDetails.setImageResource(0);
            Toast.makeText(this, R.string.unable_to_load_image, Toast.LENGTH_SHORT).show();
        }
    }

    private void removeAdvert() {
        if (currentAdvert == null) {
            return;
        }

        executorService.execute(() -> {
            database.advertDao().deleteAdvert(currentAdvert);
            runOnUiThread(() -> {
                Toast.makeText(AdvertDetailsActivity.this, R.string.advert_removed, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
