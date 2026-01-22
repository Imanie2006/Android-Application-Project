package com.example.u_taste.test;

import static org.junit.Assert.*;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.u_taste.AppDatabase;
import com.example.u_taste.User;
import com.example.u_taste.UserRole;
import com.example.u_taste.dao.UserDao;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

/**
 * Fully working JUnit tests for UserDao.
 * Compatible with your User + UserDao + AppDatabase.
 */
public class UserDaoTest {

    private AppDatabase db;
    private UserDao userDao;

    @Before
    public void setup() {
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();

        userDao = db.userDao();
    }

    @After
    public void cleanup() throws IOException {
        db.close();
    }

    @Test
    public void insertUser_success() {
        User u = new User("John", "Doe", "john", "1234", UserRole.ADMINISTRATOR);
        userDao.insert(u);

        List<User> all = userDao.getAllUsers();
        assertEquals(1, all.size());
        assertEquals("john", all.get(0).getUsername());
    }

    @Test
    public void getUserByUsername_returnsCorrectUser() {
        User u = new User("Jane", "Smith", "jane", "pass", UserRole.CHEF);
        userDao.insert(u);

        User result = userDao.getUserByUsername("jane");
        assertNotNull(result);
        assertEquals("pass", result.getPassword());
    }

    @Test
    public void updateUser_success() {
        User u = new User("John", "Doe", "john", "1234", UserRole.CHEF);
        userDao.insert(u);

        u.setPassword("abcd");
        userDao.update(u);

        User updated = userDao.getUserByUsername("john");
        assertEquals("abcd", updated.getPassword());
    }

    @Test
    public void deleteUser_removesUser() {
        User u = new User("John", "Doe", "john", "1234", UserRole.WAITER);
        userDao.insert(u);

        userDao.delete(u);

        List<User> all = userDao.getAllUsers();
        assertTrue(all.isEmpty());
    }

    @Test
    public void deleteUsersByRole_removesOnlyThatRole() {
        userDao.insert(new User("A", "A", "admin", "1", UserRole.ADMINISTRATOR));
        userDao.insert(new User("B", "B", "chef", "2", UserRole.CHEF));
        userDao.insert(new User("C", "C", "wait", "3", UserRole.WAITER));

        userDao.deleteUsersByRole(UserRole.WAITER);

        List<User> all = userDao.getAllUsers();
        assertEquals(2, all.size());
    }

    @Test
    public void getUserById_returnsCorrectUser() {
        User u = new User("John", "Doe", "john", "1234", UserRole.CHEF);
        userDao.insert(u);

        int id = userDao.getAllUsers().get(0).getPrimaryKey();
        User found = userDao.getUserById(id);

        assertEquals("john", found.getUsername());
    }

    @Test
    public void multipleUsers_insertsCorrectCount() {
        for (int i = 0; i < 4; i++) {
            userDao.insert(new User("A", "B", "u"+i, "pw", UserRole.WAITER));
        }

        assertEquals(4, userDao.getAllUsers().size());
    }

    @Test
    public void updatingUser_preservesPrimaryKey() {
        User u = new User("John", "Doe", "john", "1234", UserRole.CHEF);
        userDao.insert(u);

        int id = userDao.getAllUsers().get(0).getPrimaryKey();

        u.setPassword("newpass");
        userDao.update(u);

        User updated = userDao.getUserById(id);
        assertEquals("newpass", updated.getPassword());
    }

    @Test
    public void getAllUsers_emptyAtStart() {
        assertTrue(userDao.getAllUsers().isEmpty());
    }
}
