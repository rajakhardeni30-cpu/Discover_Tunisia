package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesManager {
    private static final String PREF_NAME = "discover_tunisia_favorites";
    private static final String KEY_FAVORITES = "favorites_list";
    private static final String KEY_INITIALIZED = "demo_initialized";

    private final SharedPreferences prefs;
    private final Gson gson;

    public FavoritesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        seedInitialFavoritesIfFirstLaunch();
    }

    private void seedInitialFavoritesIfFirstLaunch() {
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            List<DestinationItem> samples = new ArrayList<>();
            samples.add(new DestinationItem("1", "Sidi Bou Saïd", "Tunis", "Culture", 4.9, R.drawable.img_1, 36.8687, 10.3417));
            samples.add(new DestinationItem("2", "Amphithéâtre d'El Jem", "Mahdia", "Histoire", 4.8, R.drawable.img_2, 35.2964, 10.7069));
            samples.add(new DestinationItem("3", "Oasis de Chebika", "Tozeur", "Sahara", 4.9, R.drawable.img_3, 34.3192, 7.9353));
            samples.add(new DestinationItem("4", "Plage de Kelibia", "Nabeul", "Plages", 4.7, R.drawable.img, 36.8375, 11.1139));
            saveFavorites(samples);
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply();
        }
    }

    public List<DestinationItem> getFavorites() {
        String json = prefs.getString(KEY_FAVORITES, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<DestinationItem>>() {}.getType();
        List<DestinationItem> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    public void saveFavorites(List<DestinationItem> list) {
        prefs.edit().putString(KEY_FAVORITES, gson.toJson(list)).apply();
    }

    public void addFavorite(DestinationItem item) {
        List<DestinationItem> list = getFavorites();
        for (DestinationItem existing : list) {
            if (existing.getId().equals(item.getId())) {
                return;
            }
        }
        list.add(0, item);
        saveFavorites(list);
    }

    public void removeFavorite(String id) {
        List<DestinationItem> list = getFavorites();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(id)) {
                list.remove(i);
                break;
            }
        }
        saveFavorites(list);
    }

    public boolean isFavorite(String id) {
        for (DestinationItem item : getFavorites()) {
            if (item.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }
}