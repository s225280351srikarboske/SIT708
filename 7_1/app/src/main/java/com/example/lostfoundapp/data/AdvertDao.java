package com.example.lostfoundapp.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.lostfoundapp.model.Advert;

import java.util.List;

@Dao
public interface AdvertDao {

    @Insert
    void insertAdvert(Advert advert);

    @Delete
    void deleteAdvert(Advert advert);

    @Query("SELECT * FROM adverts ORDER BY id DESC")
    List<Advert> getAllAdverts();

    @Query("SELECT * FROM adverts WHERE category = :category ORDER BY id DESC")
    List<Advert> getAdvertsByCategory(String category);

    @Query("SELECT * FROM adverts WHERE id = :advertId LIMIT 1")
    Advert getAdvertById(int advertId);
}
