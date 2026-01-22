package com.example.u_taste.test;

import com.example.u_taste.User;
import com.example.u_taste.UserRole;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class UserTest {

    @Test
    public void constructor_setsFieldsCorrectly() {
        User u = new User(
                "John",
                "Doe",
                "john123",
                "secret",
                UserRole.CHEF
        );

        assertEquals("John", u.getFirstName());
        assertEquals("Doe", u.getLastName());
        assertEquals("john123", u.getUsername());
        assertEquals("secret", u.getPassword());
        assertEquals(UserRole.CHEF, u.getRole());
        assertNotNull(u.getCreatedAt());
        assertNotNull(u.getUpdatedAt());
    }

    @Test
    public void setters_updateValues() {
        User u = new User(
                "John",
                "Doe",
                "john123",
                "secret",
                UserRole.WAITER
        );

        u.setFirstName("Jane");
        u.setLastName("Smith");
        u.setUsername("jane_smith");
        u.setPassword("zoro");
        u.setRole(UserRole.ADMINISTRATOR);

        assertEquals("Jane", u.getFirstName());
        assertEquals("Smith", u.getLastName());
        assertEquals("jane_smith", u.getUsername());
        assertEquals("newpass", u.getPassword());
        assertEquals(UserRole.ADMINISTRATOR, u.getRole());
    }
}
