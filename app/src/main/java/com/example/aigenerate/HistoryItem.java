package com.example.aigenerate;

public class HistoryItem {
    public String caption;
    public String date;
    public boolean isFavorite;

    public HistoryItem(String caption, String date, boolean isFavorite) {
        this.caption    = caption;
        this.date       = date;
        this.isFavorite = isFavorite;
    }
}
