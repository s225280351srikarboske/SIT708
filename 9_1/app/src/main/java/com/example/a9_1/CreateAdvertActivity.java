package com.example.a9_1;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CreateAdvertActivity extends AppCompatActivity {
    public static final String EXTRA_ADVERT_ID = "advert_id";
    private static final int REQUEST_LOCATION_PERMISSION = 1002;
    private static final double MELBOURNE_LATITUDE = -37.8136;
    private static final double MELBOURNE_LONGITUDE = 144.9631;
    private static final String MELBOURNE_ADDRESS = "Melbourne VIC, Australia";

    private RadioGroup radioGroupType;
    private EditText editName;
    private EditText editPhone;
    private EditText editDescription;
    private EditText editDate;
    private EditText editAddress;
    private Button buttonCurrentLocation;
    private Button buttonSave;
    private Button buttonDelete;
    private DBHelper dbHelper;
    private Calendar selectedDate;
    private int advertId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        dbHelper = new DBHelper(this);

        radioGroupType = findViewById(R.id.radioGroupType);
        editName = findViewById(R.id.editTextName);
        editPhone = findViewById(R.id.editTextPhone);
        editDescription = findViewById(R.id.editTextDescription);
        editDate = findViewById(R.id.editTextDate);
        editAddress = findViewById(R.id.editTextAddress);
        buttonSave = findViewById(R.id.buttonSave);
        buttonDelete = findViewById(R.id.buttonDelete);

        editDate.setInputType(InputType.TYPE_NULL);
        editDate.setFocusable(false);
        editDate.setClickable(true);
        editDate.setOnClickListener(v -> showDatePickerDialog());

        buttonCurrentLocation = findViewById(R.id.buttonCurrentLocation);
        buttonCurrentLocation.setOnClickListener(v -> setMelbourneLocation());
        buttonSave.setOnClickListener(v -> saveAdvert());
        buttonDelete.setOnClickListener(v -> confirmDelete());

        if (getIntent() != null && getIntent().hasExtra(EXTRA_ADVERT_ID)) {
            advertId = getIntent().getIntExtra(EXTRA_ADVERT_ID, -1);
            if (advertId != -1) {
                loadAdvert(advertId);
            }
        }
    }

    private void showDatePickerDialog() {
        if (selectedDate == null) {
            selectedDate = Calendar.getInstance();
        }
        int year = selectedDate.get(Calendar.YEAR);
        int month = selectedDate.get(Calendar.MONTH);
        int day = selectedDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (DatePicker view, int selectedYear, int selectedMonth, int selectedDay) -> {
                    selectedDate.set(selectedYear, selectedMonth, selectedDay);
                    updateDateField();
                }, year, month, day);
        datePickerDialog.show();
    }

    private void updateDateField() {
        if (selectedDate != null) {
            String formattedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                    selectedDate.get(Calendar.DAY_OF_MONTH),
                    selectedDate.get(Calendar.MONTH) + 1,
                    selectedDate.get(Calendar.YEAR));
            editDate.setText(formattedDate);
        }
    }

    private void loadAdvert(int id) {
        Advert advert = dbHelper.getAdvertById(id);
        if (advert == null) {
            Toast.makeText(this, "Advert not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (advert.getType().equalsIgnoreCase("Found")) {
            ((RadioButton) findViewById(R.id.radioFound)).setChecked(true);
        } else {
            ((RadioButton) findViewById(R.id.radioLost)).setChecked(true);
        }
        editName.setText(advert.getName());
        editPhone.setText(advert.getPhone());
        editDescription.setText(advert.getDescription());
        editDate.setText(advert.getDate());
        editAddress.setText(advert.getLocation());
        selectedDate = Calendar.getInstance();
        String[] parts = advert.getDate().split("/");
        if (parts.length == 3) {
            try {
                selectedDate.set(Integer.parseInt(parts[2]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[0]));
            } catch (NumberFormatException ignored) {
            }
        }
        buttonSave.setText("Update");
        buttonDelete.setVisibility(View.VISIBLE);
    }

    private void saveAdvert() {
        int checkedId = radioGroupType.getCheckedRadioButtonId();
        RadioButton selectedButton = findViewById(checkedId);
        String type = selectedButton != null ? selectedButton.getText().toString() : "Lost";
        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String address = editAddress.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || description.isEmpty() || date.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill all fields and enter a full address.", Toast.LENGTH_LONG).show();
            return;
        }

        if (address.equals(MELBOURNE_ADDRESS)) {
            saveAdvertWithCoordinates(type, name, phone, description, date, address,
                    MELBOURNE_LATITUDE, MELBOURNE_LONGITUDE);
        } else {
            geocodeAddressAndSave(type, name, phone, description, date, address);
        }
    }

    private void geocodeAddressAndSave(String type, String name, String phone, String description,
                                       String date, String addressText) {
        new Thread(() -> {
            // Bias the geocoder toward Australia to improve results for Australian addresses.
            Geocoder geocoder = new Geocoder(CreateAdvertActivity.this, new Locale("en", "AU"));
            try {
                List<Address> addresses = geocoder.getFromLocationName(addressText, 1);
                if (addresses == null || addresses.isEmpty()) {
                    runOnUiThread(() -> Toast.makeText(CreateAdvertActivity.this,
                            "Please enter a valid address", Toast.LENGTH_LONG).show());
                    return;
                }
                Address address = addresses.get(0);
                double latitude = address.getLatitude();
                double longitude = address.getLongitude();

                Advert advert = new Advert(type, name, phone, description, date, addressText, latitude, longitude);
                boolean success;
                if (advertId == -1) {
                    success = dbHelper.insertAdvert(advert);
                } else {
                    advert = new Advert(advertId, type, name, phone, description, date, addressText, latitude, longitude);
                    success = dbHelper.updateAdvert(advert);
                }

                runOnUiThread(() -> {
                    if (success) {
                        String message = advertId == -1 ? "Advert saved successfully." : "Advert updated successfully.";
                        Toast.makeText(CreateAdvertActivity.this, message, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(CreateAdvertActivity.this, "Unable to save advert.", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(CreateAdvertActivity.this,
                        "Please enter a valid address", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void confirmDelete() {
        if (advertId == -1) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete advert")
                .setMessage("Are you sure you want to delete this advert?")
                .setPositiveButton("Yes", (dialog, which) -> deleteAdvert())
                .setNegativeButton("No", null)
                .show();
    }

    private void setMelbourneLocation() {
        editAddress.setText(MELBOURNE_ADDRESS);
        Toast.makeText(this, "Current location set to Melbourne VIC", Toast.LENGTH_SHORT).show();
    }

    private void saveAdvertWithCoordinates(String type, String name, String phone, String description,
                                          String date, String addressText, double latitude, double longitude) {
        Advert advert = new Advert(type, name, phone, description, date, addressText, latitude, longitude);
        boolean success;
        if (advertId == -1) {
            success = dbHelper.insertAdvert(advert);
        } else {
            advert = new Advert(advertId, type, name, phone, description, date, addressText, latitude, longitude);
            success = dbHelper.updateAdvert(advert);
        }
        if (success) {
            String message = advertId == -1 ? "Advert saved successfully." : "Advert updated successfully.";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to save advert.", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteAdvert() {
        if (advertId == -1) {
            return;
        }
        boolean deleted = dbHelper.deleteAdvert(advertId);
        if (deleted) {
            Toast.makeText(this, "Advert deleted.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to delete advert.", Toast.LENGTH_SHORT).show();
        }
    }
}
