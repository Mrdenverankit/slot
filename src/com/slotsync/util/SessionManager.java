package com.slotsync.util;

import com.slotsync.model.User;

/** Holds the currently logged-in user for the session. */
public class SessionManager {
    private static User current;

    public static void setUser(User u) { current = u; }
    public static User getUser() { return current; }
    public static void logout() { current = null; }
}
