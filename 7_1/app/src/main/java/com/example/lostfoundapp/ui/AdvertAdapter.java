package com.example.lostfoundapp.ui;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lostfoundapp.R;
import com.example.lostfoundapp.model.Advert;

import java.util.ArrayList;
import java.util.List;

public class AdvertAdapter extends RecyclerView.Adapter<AdvertAdapter.AdvertViewHolder> {

    private final List<Advert> advertList = new ArrayList<>();
    private final OnAdvertClickListener onAdvertClickListener;

    public AdvertAdapter(OnAdvertClickListener onAdvertClickListener) {
        this.onAdvertClickListener = onAdvertClickListener;
    }

    public void setAdvertList(List<Advert> adverts) {
        advertList.clear();
        advertList.addAll(adverts);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdvertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_advert, parent, false);
        return new AdvertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdvertViewHolder holder, int position) {
        Advert advert = advertList.get(position);
        holder.textViewAdvertName.setText(advert.getName());
        holder.textViewAdvertCategory.setText("Category: " + advert.getCategory());
        holder.textViewAdvertType.setText("Type: " + advert.getAdvertType());
        holder.textViewAdvertLocation.setText("Location: " + advert.getLocation());
        holder.textViewAdvertTimestamp.setText("Posted: " + advert.getPostedTimestamp());

        try {
            holder.imageViewAdvert.setImageURI(Uri.parse(advert.getImageUri()));
        } catch (Exception exception) {
            holder.imageViewAdvert.setImageResource(0);
        }

        holder.itemView.setOnClickListener(view -> onAdvertClickListener.onAdvertClick(advert));
    }

    @Override
    public int getItemCount() {
        return advertList.size();
    }

    static class AdvertViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewAdvert;
        TextView textViewAdvertName;
        TextView textViewAdvertCategory;
        TextView textViewAdvertType;
        TextView textViewAdvertLocation;
        TextView textViewAdvertTimestamp;

        AdvertViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewAdvert = itemView.findViewById(R.id.imageViewAdvert);
            textViewAdvertName = itemView.findViewById(R.id.textViewAdvertName);
            textViewAdvertCategory = itemView.findViewById(R.id.textViewAdvertCategory);
            textViewAdvertType = itemView.findViewById(R.id.textViewAdvertType);
            textViewAdvertLocation = itemView.findViewById(R.id.textViewAdvertLocation);
            textViewAdvertTimestamp = itemView.findViewById(R.id.textViewAdvertTimestamp);
        }
    }

    public interface OnAdvertClickListener {
        void onAdvertClick(Advert advert);
    }
}
