package com.example.homefinder;

public class Property {
    private final String title;
    private final String location;
    private final int price;
    private final int bedrooms;
    private final String type;
    private boolean favorite;

    public Property(String title, String location, int price, int bedrooms, String type) {
        this.title = title;
        this.location = location;
        this.price = price;
        this.bedrooms = bedrooms;
        this.type = type;
        this.favorite = false;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public int getPrice() {
        return price;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public String getType() {
        return type;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void toggleFavorite() {
        favorite = !favorite;
    }
}
