package com.example.sportbookingapp.util;

public final class Constants {
    private Constants() {
        // Mencegah pembuatan objek Constants
    }

    // Ganti dengan IPv4 laptop (misal: "http://192.168.1") jika tes di HP asli
    public static final String BASE_URL = "http://10.88.88.33:8000/api/mobile/v1/";
    public static final String PREF_NAME = "system_session";
    public static final String TOKEN_KEY = "token";
}