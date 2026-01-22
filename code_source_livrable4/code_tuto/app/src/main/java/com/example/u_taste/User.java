package com.example.u_taste;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import java.time.LocalDateTime;

@Entity(tableName = "users")
@TypeConverters({Converters.class})
public class User {

    @PrimaryKey(autoGenerate = true)
    private int primaryKey;

    private String username;
    private String password;
    private UserRole role;

    private String firstName;
    private String lastName;

    private String createdAt;
    private String updatedAt;


    // MAIN CONSTRUCTOR (Room)
    public User(String firstName,
                String lastName,
                String username,
                String password,
                UserRole role) {

        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.role = role;

        this.createdAt = LocalDateTime.now().toString();
        this.updatedAt = LocalDateTime.now().toString();
    }

    // Convenience constructor ignored by Room
    @Ignore
    public User(String username, String password, UserRole role) {
        this("", "", username, password, role);
    }



    public int getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(int primaryKey) {
        this.primaryKey = primaryKey;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // ✅ FIX ADDED — Room needs this setter!
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    // ✅ FIX ADDED — Room needs this setter!
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
