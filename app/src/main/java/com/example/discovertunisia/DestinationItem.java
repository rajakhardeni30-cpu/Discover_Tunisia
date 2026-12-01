package com.example.discovertunisia;

public class DestinationItem {
    private String id;
    private String name;
    private String region;
    private String category;
    private double rating;
    private int imageResId;
    private double latitude;
    private double longitude;

    public DestinationItem(String id, String name, String region, String category,
                           double rating, int imageResId, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.region = region;
        this.category = category;
        this.rating = rating;
        this.imageResId = imageResId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getCategory() {
        return category;
    }

    public double getRating() {
        return rating;
    }

    public int getImageResId() {
        return imageResId;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}