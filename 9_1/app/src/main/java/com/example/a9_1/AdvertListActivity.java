package com.example.a9_1;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class AdvertListActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private AdvertAdapter adapter;
    private List<Advert> adverts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_list);

        dbHelper = new DBHelper(this);
        ListView listView = findViewById(R.id.listViewAdverts);

        adverts = new ArrayList<>();
        adapter = new AdvertAdapter(this, adverts);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Advert advert = adverts.get(position);
            Intent intent = new Intent(AdvertListActivity.this, CreateAdvertActivity.class);
            intent.putExtra(CreateAdvertActivity.EXTRA_ADVERT_ID, advert.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAdverts();
    }

    private void loadAdverts() {
        adverts.clear();
        adverts.addAll(dbHelper.getAllAdverts());
        adapter.notifyDataSetChanged();

        if (adverts.isEmpty()) {
            Toast.makeText(this, "No adverts available. Create a new advert first.", Toast.LENGTH_LONG).show();
        }
    }

    private static class AdvertAdapter extends ArrayAdapter<Advert> {
        private final LayoutInflater inflater;

        public AdvertAdapter(Context context, List<Advert> adverts) {
            super(context, 0, adverts);
            inflater = LayoutInflater.from(context);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.item_advert, parent, false);
            }

            Advert advert = getItem(position);
            if (advert != null) {
                TextView textViewTypeName = convertView.findViewById(R.id.textViewTypeName);
                TextView textViewDate = convertView.findViewById(R.id.textViewDate);
                TextView textViewAddress = convertView.findViewById(R.id.textViewAddress);
                TextView textViewPhone = convertView.findViewById(R.id.textViewPhone);

                textViewTypeName.setText(advert.getType() + ": " + advert.getName());
                textViewDate.setText("Date: " + advert.getDate());
                textViewAddress.setText("Address: " + advert.getLocation());
                textViewPhone.setText("Phone: " + advert.getPhone());
            }
            return convertView;
        }
    }
}
