package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UsersAuthManager {

    private static final String PREFS_USERS = "DiscoverKe9UDk2eYoMm9CAJhsv2CBGW7CUFSPNhu";
    private static final String KEY_USERS_LIST = "registered_users_json";

    public static class RegisteredUser {
        public String name;
        public String email;
        public String passwordHash;

        public RegisteredUser(String name, String email, String passwordHash) {
            this.name = name;
            this.email = email;
            this.passwordHash = passwordHash;
        }
    }

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public UsersAuthManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_USERS, Context.MODE_PRIVATE);
    }

    public List<RegisteredUser> getAllUsers() {
        String json = prefs.getString(KEY_USERS_LIST, null);
        if (TextUtils.isEmpty(json)) {
            return new ArrayList<>();
        }
        Type listType = new TypeToken<ArrayList<RegisteredUser>>() {}.getType();
        List<RegisteredUser> users = gson.fromJson(json, listType);
        return users != null ? users : new ArrayList<>();
    }

    public boolean isEmailRegistered(String email) {
        return findUserByEmail(email) != null;
    }

    public RegisteredUser findUserByEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return null;
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        for (RegisteredUser user : getAllUsers()) {
            if (user.email != null && user.email.trim().toLowerCase(Locale.ROOT).equals(normalizedEmail)) {
                return user;
            }
        }
        return null;
    }

    public void registerOrUpdateUser(String name, String email, String plainPassword) {
        if (TextUtils.isEmpty(email)) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String cleanName = !TextUtils.isEmpty(name) ? name.trim() : deriveNameFromEmail(normalizedEmail);
        String hashedPassword = !TextUtils.isEmpty(plainPassword) ? hashPassword(plainPassword) : null;

        List<RegisteredUser> users = getAllUsers();
        boolean updated = false;
        for (RegisteredUser user : users) {
            if (user.email != null && user.email.trim().toLowerCase(Locale.ROOT).equals(normalizedEmail)) {
                user.name = cleanName;
                if (hashedPassword != null) {
                    user.passwordHash = hashedPassword;
                }
                updated = true;
                break;
            }
        }

        if (!updated) {
            users.add(new RegisteredUser(cleanName, normalizedEmail, hashedPassword));
        }

        prefs.edit().putString(KEY_USERS_LIST, gson.toJson(users)).apply();
    }

    public void updateUserName(String email, String newName) {
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(newName)) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        List<RegisteredUser> users = getAllUsers();
        for (RegisteredUser user : users) {
            if (user.email != null && user.email.trim().toLowerCase(Locale.ROOT).equals(normalizedEmail)) {
                user.name = newName.trim();
                prefs.edit().putString(KEY_USERS_LIST, gson.toJson(users)).apply();
                return;
            }
        }
    }

    public RegisteredUser authenticate(String email, String plainPassword) {
        RegisteredUser user = findUserByEmail(email);
        if (user == null || TextUtils.isEmpty(plainPassword) || TextUtils.isEmpty(user.passwordHash)) {
            return null;
        }
        String enteredHash = hashPassword(plainPassword);
        if (user.passwordHash.equals(enteredHash)) {
            return user;
        }
        return null;
    }

    private String hashPassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public static String deriveNameFromEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return "Voyageur";
        }
        int atIndex = email.indexOf('@');
        String prefix = atIndex > 0 ? email.substring(0, atIndex) : email;
        prefix = prefix.replace('.', ' ').replace('_', ' ').replace('-', ' ').trim();
        if (TextUtils.isEmpty(prefix)) {
            return "Voyageur";
        }
        return Character.toUpperCase(prefix.charAt(0)) + prefix.substring(1);
    }
}