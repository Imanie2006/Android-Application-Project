package com.example.u_taste.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.u_taste.User;
import com.example.u_taste.UserRole;

import java.util.List;

@Dao
public interface UserDao {

    @Insert
    long insert(User user);  // returns PK for new users

    @Query("SELECT * FROM users WHERE primaryKey = :id LIMIT 1")
    User getUserById(int id);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users")
    List<User> getAllUsers();


    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    @Query("SELECT * FROM users WHERE role = :role")
    List<User> getUsersByRole(UserRole role);

    @Update
    void update(User user);

    @Delete
    void delete(User user);
}
