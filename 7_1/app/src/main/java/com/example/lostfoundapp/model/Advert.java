package com.example.lostfoundapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "adverts")
public class Advert {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String advertType;
    private String name;
    private String phone;
    private String description;
    private String itemDate;
    private String location;
    private String category;
    private String imageUri;
    private String postedTimestamp;

    public Advert(String advertType, String name, String phone, String description,
                  String itemDate, String location, String category,
                  String imageUri, String postedTimestamp) {
        this.advertType = advertType;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.itemDate = itemDate;
        this.location = location;
        this.category = category;
        this.imageUri = imageUri;
        this.postedTimestamp = postedTimestamp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAdvertType() {
        return advertType;
    }

    public void setAdvertType(String advertType) {
        this.advertType = advertType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getItemDate() {
        return itemDate;
    }

    public void setItemDate(String itemDate) {
        this.itemDate = itemDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getPostedTimestamp() {
        return postedTimestamp;
    }

    public void setPostedTimestamp(String postedTimestamp) {
        this.postedTimestamp = postedTimestamp;
    }
}
