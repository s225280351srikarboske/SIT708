package com.example.a9_1;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;

import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private static final int REQUEST_LOCATION_PERMISSION = 2001;
    private static final LatLng MELBOURNE_FALLBACK = new LatLng(-37.8136, 144.9631);

    private GoogleMap googleMap;
    private DBHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private EditText editTextRadius;
    private Button buttonFilter;
    private Button buttonShowAll;
    private TextView textViewLocationStatus;
    private LatLng currentLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        Log.d("MapActivity", "MapActivity started");
        dbHelper = new DBHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        editTextRadius = findViewById(R.id.editTextRadius);
        buttonFilter = findViewById(R.id.buttonFilter);
        buttonShowAll = findViewById(R.id.buttonShowAll);
        textViewLocationStatus = findViewById(R.id.textViewLocationStatus);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Toast.makeText(this, "Map fragment not found.", Toast.LENGTH_LONG).show();
        }

        buttonFilter.setOnClickListener(v -> showFilteredMarkers());
        buttonShowAll.setOnClickListener(v -> showAllMarkers());

        requestLocationPermission();
    }

    @Override
    public void onMapReady(GoogleMap map) {
        Log.d("MapActivity", "Map ready");
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
        }
        // Default camera position is Melbourne, VIC, Australia.
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(MELBOURNE_FALLBACK, 10f));
        Toast.makeText(this, "Map loaded. Check API key if tiles are blank.", Toast.LENGTH_SHORT).show();
        showAllMarkers();
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        } else {
            fetchCurrentLocation();
        }
    }

    private void fetchCurrentLocation() {
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                            Log.d("MapActivity", "Detected current location: " + currentLatLng.latitude + ", " + currentLatLng.longitude);
                            textViewLocationStatus.setText("Current location: " + String.format("%.5f, %.5f", currentLatLng.latitude, currentLatLng.longitude));
                        } else {
                            // Fallback to Melbourne if GPS/current location is unavailable.
                            currentLatLng = MELBOURNE_FALLBACK;
                            Log.d("MapActivity", "Current location unavailable. Using Melbourne fallback: " + currentLatLng.latitude + ", " + currentLatLng.longitude);
                            textViewLocationStatus.setText("Using fallback location: Melbourne VIC, Australia");
                        }
                    });
        } catch (SecurityException e) {
            textViewLocationStatus.setText("Location permission is required to filter by radius.");
        }
    }

    private void showAllMarkers() {
        if (googleMap == null) {
            return;
        }
        googleMap.clear();
        List<Advert> adverts = dbHelper.getAllAdverts();
        if (adverts.isEmpty()) {
            Toast.makeText(this, "No adverts available to show on map", Toast.LENGTH_LONG).show();
            return;
        }

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        Log.d("MapActivity", "Number of adverts loaded: " + adverts.size());
        int markerCount = 0;
        for (Advert advert : adverts) {
            double lat = advert.getLatitude();
            double lng = advert.getLongitude();
            Log.d("MapActivity", "Advert " + advert.getId() + " lat=" + lat + " lng=" + lng);
            if (lat == 0.0 && lng == 0.0) {
                continue;
            }
            LatLng position = new LatLng(lat, lng);
            builder.include(position);
            markerCount++;
            googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(advert.getType() + ": " + advert.getName())
                    .snippet(advert.getDate() + " | " + advert.getLocation() + " | " + advert.getPhone())
                    .icon(BitmapDescriptorFactory.defaultMarker(advert.getType().equalsIgnoreCase("Found") ? BitmapDescriptorFactory.HUE_BLUE : BitmapDescriptorFactory.HUE_RED)));
        }

        if (markerCount > 0) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
        } else {
            Toast.makeText(this, "No valid map coordinates available.", Toast.LENGTH_LONG).show();
        }
    }

    private void showFilteredMarkers() {
        if (googleMap == null) {
            return;
        }
        String radiusText = editTextRadius.getText().toString().trim();
        if (radiusText.isEmpty()) {
            Toast.makeText(this, "Enter a radius in kilometres.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentLatLng == null) {
            currentLatLng = MELBOURNE_FALLBACK;
            textViewLocationStatus.setText("Using fallback location: Melbourne VIC, Australia");
            Toast.makeText(this, "Using Melbourne fallback location for radius search.", Toast.LENGTH_SHORT).show();
        }

        double radiusKm;
        try {
            radiusKm = Double.parseDouble(radiusText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number for radius.", Toast.LENGTH_SHORT).show();
            return;
        }

        googleMap.clear();
        List<Advert> adverts = dbHelper.getAllAdverts();
        Log.d("MapActivity", "Number of adverts loaded: " + adverts.size());
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        int count = 0;
        for (Advert advert : adverts) {
            double lat = advert.getLatitude();
            double lng = advert.getLongitude();
            Log.d("MapActivity", "Advert " + advert.getId() + " lat=" + lat + " lng=" + lng);
            if (lat == 0.0 && lng == 0.0) {
                continue;
            }
            float[] results = new float[1];
            Location.distanceBetween(currentLatLng.latitude, currentLatLng.longitude,
                    lat, lng, results);
            double distanceKm = results[0] / 1000.0;
            if (distanceKm <= radiusKm) {
                count++;
                LatLng position = new LatLng(lat, lng);
                builder.include(position);
                googleMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(advert.getType() + ": " + advert.getName())
                        .snippet(advert.getDate() + " | " + advert.getLocation() + " | " + advert.getPhone())
                        .icon(BitmapDescriptorFactory.defaultMarker(advert.getType().equalsIgnoreCase("Found") ? BitmapDescriptorFactory.HUE_BLUE : BitmapDescriptorFactory.HUE_RED)));
            }
        }

        if (count == 0) {
            Toast.makeText(this, "No adverts found within " + radiusKm + " km.", Toast.LENGTH_LONG).show();
        } else {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150));
            Toast.makeText(this, count + " advert(s) found within " + radiusKm + " km.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (googleMap != null && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    googleMap.setMyLocationEnabled(true);
                }
                fetchCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
