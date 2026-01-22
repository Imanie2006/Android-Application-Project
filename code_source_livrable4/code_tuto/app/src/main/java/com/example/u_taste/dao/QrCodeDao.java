package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.u_taste.model.QrCode;


import java.util.List;

@Dao
public interface QrCodeDao {

    /**  Insert a  QR code and return its ID */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(QrCode qrCode);


    @Update
    void update(QrCode qrCode);


    @Delete
    void delete(QrCode qrCode);


    @Query("SELECT * FROM qrcodes ORDER BY id DESC")
    List<QrCode> getAll();


    @Query("SELECT * FROM qrcodes WHERE id = :id LIMIT 1")
    QrCode getById(long id);
}
