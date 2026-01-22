package com.example.u_taste.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "qrcodes")
public class QrCode {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String codeData;
    private String createdAt;

    public QrCode(String codeData, String createdAt) {
        this.codeData = codeData;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodeData() {
        return codeData;
    }

    public void setCodeData(String codeData) {
        this.codeData = codeData;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }


    public String getTitle() {
        return codeData;
    }
}
