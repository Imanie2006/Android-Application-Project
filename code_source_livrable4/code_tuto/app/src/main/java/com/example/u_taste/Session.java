package com.example.u_taste;

public final class Session {
    private static User current;

    public static void set(User u) {
        current = u;
    }

    public static User get() {
        return current;
    }

    public static void clear() {
        current = null;
    }
}
