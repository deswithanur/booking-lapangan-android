package com.example.sportbookingapp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sportbookingapp.network.RetrofitClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final int COLOR_GREEN = Color.parseColor("#168A55");
    private static final int COLOR_DARK = Color.parseColor("#111827");
    private static final int COLOR_GRAY = Color.parseColor("#6B7280");

    private TextView chipBadminton;
    private TextView chipFutsal;
    private TextView chipTenis;
    private TextView chipBasket;

    private TextView tvNavHome;
    private TextView tvNavFutsal;
    private TextView tvNavBasket;
    private TextView tvNavProfile;

    private TextView tvPromoTitle;
    private ImageView ivBannerPhoto;
    private TextView tvSectionTitle;
    private TextView tvVenueName;
    private TextView tvVenueMeta;
    private TextView tvVenuePrice;
    private TextView tvVenueFacilities;
    private ImageView ivVenuePhoto;

    private String currentSport = "Badminton";
    private String currentBottomTab = "Home";

    // Menyimpan ID dan harga asli dari database Laravel
    private int selectedCourtId = 1;
    private int selectedPricePerHour = 50000;
    private String selectedCourtName = "Golden Arena Badminton";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chipBadminton = findViewById(R.id.chipBadminton);
        chipFutsal = findViewById(R.id.chipFutsal);
        chipTenis = findViewById(R.id.chipTenis);
        chipBasket = findViewById(R.id.chipBasket);

        if (chipTenis != null) {
            chipTenis.setVisibility(View.GONE);
        }

        tvNavHome = findViewById(R.id.tvNavHome);
        tvNavFutsal = findViewById(R.id.tvNavFutsal);
        tvNavBasket = findViewById(R.id.tvNavBasket);
        tvNavProfile = findViewById(R.id.tvNavProfile);

        tvPromoTitle = findViewById(R.id.tvPromoTitle);
        ivBannerPhoto = findViewById(R.id.ivBannerPhoto);
        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        tvVenueName = findViewById(R.id.tvVenueName);
        tvVenueMeta = findViewById(R.id.tvVenueMeta);
        tvVenuePrice = findViewById(R.id.tvVenuePrice);
        tvVenueFacilities = findViewById(R.id.tvVenueFacilities);
        ivVenuePhoto = findViewById(R.id.ivVenuePhoto);

        setupTopChips();
        setupBottomNav();
        setupSearch();
        setupActions();

        selectSport("Badminton", "Home");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if ("Profile".equals(currentBottomTab)) {
            currentBottomTab = "Home";
            updateBottomNavStyles();
        }
    }

    private void setupTopChips() {
        if (chipBadminton != null) chipBadminton.setOnClickListener(v -> selectSport("Badminton", "Home"));
        if (chipFutsal != null) chipFutsal.setOnClickListener(v -> selectSport("Futsal", "Futsal"));
        if (chipBasket != null) chipBasket.setOnClickListener(v -> selectSport("Basket", "Basket"));
    }

    private void setupBottomNav() {
        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navFutsal = findViewById(R.id.navFutsal);
        LinearLayout navBasket = findViewById(R.id.navBasket);
        LinearLayout navProfile = findViewById(R.id.navProfile);

        if (navHome != null) navHome.setOnClickListener(v -> selectSport("Badminton", "Home"));
        if (navFutsal != null) navFutsal.setOnClickListener(v -> selectSport("Futsal", "Futsal"));
        if (navBasket != null) navBasket.setOnClickListener(v -> selectSport("Basket", "Basket"));
        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                currentBottomTab = "Profile";
                updateBottomNavStyles();
                Intent profileIntent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(profileIntent);
            });
        }
    }
    private void setupSearch() {
        EditText etSearchVenue = findViewById(R.id.etSearchVenue);
        if (etSearchVenue == null) return;

        etSearchVenue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s.toString().trim().toLowerCase();
                if (q.contains("futsal")) selectSport("Futsal", "Futsal");
                else if (q.contains("basket")) selectSport("Basket", "Basket");
                else if (q.contains("badminton")) selectSport("Badminton", "Home");
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void setupActions() {
        Button btnClaimVoucher = findViewById(R.id.btnClaimVoucher);
        if (btnClaimVoucher != null) {
            btnClaimVoucher.setOnClickListener(v ->
                    Toast.makeText(this, "Voucher " + currentSport + " 20% berhasil diklaim!", Toast.LENGTH_SHORT).show()
            );
        }

        LinearLayout cardVenue = findViewById(R.id.cardVenue);
        if (cardVenue != null) {
            cardVenue.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, DetailVenueActivity.class);
                intent.putExtra("sport_type", currentSport);
                intent.putExtra("court_id", selectedCourtId);
                intent.putExtra("court_name", selectedCourtName);
                intent.putExtra("price_per_hour", selectedPricePerHour);
                startActivity(intent);
            });
        }
    }

    private void selectSport(String sport, String bottomTab) {
        currentSport = sport;
        currentBottomTab = bottomTab;

        updateChipStyles();
        updateBottomNavStyles();

        switch (sport) {
            case "Futsal":
                if (tvPromoTitle != null) tvPromoTitle.setText("Paket Latihan Futsal\nDiskon 20% Main Malam");
                if (ivBannerPhoto != null) ivBannerPhoto.setImageResource(R.drawable.img_court_futsal);
                if (tvSectionTitle != null) tvSectionTitle.setText("Rekomendasi Futsal Terdekat");
                if (tvVenueFacilities != null) tvVenueFacilities.setText("Rompi Tim • Bench • Kantin • Parkir Luas");
                if (ivVenuePhoto != null) ivVenuePhoto.setImageResource(R.drawable.img_court_futsal);
                break;

            case "Basket":
                if (tvPromoTitle != null) tvPromoTitle.setText("Mabar Basket Half & Full Court\nPromo Paket Tim");
                if (ivBannerPhoto != null) ivBannerPhoto.setImageResource(R.drawable.img_court_basket);
                if (tvSectionTitle != null) tvSectionTitle.setText("Rekomendasi Basket Terdekat");
                if (tvVenueFacilities != null) tvVenueFacilities.setText("Scoreboard • Ruang Ganti • Air Mineral • Parkir");
                if (ivVenuePhoto != null) ivVenuePhoto.setImageResource(R.drawable.img_court_basket);
                break;

            case "Badminton":
            default:
                if (tvPromoTitle != null) tvPromoTitle.setText("Main Rutin Lebih Hemat!\nDiskon 20% Main Malam");
                if (ivBannerPhoto != null) ivBannerPhoto.setImageResource(R.drawable.img_court_badminton);
                if (tvSectionTitle != null) tvSectionTitle.setText("Rekomendasi Terdekat");
                if (tvVenueFacilities != null) tvVenueFacilities.setText("Parkir • Kantin • Shower • Mushola");
                if (ivVenuePhoto != null) ivVenuePhoto.setImageResource(R.drawable.img_court_badminton);
                break;
        }

        fetchCourtFromApi(sport.toLowerCase());
    }

    private void fetchCourtFromApi(String sportKey) {
        RetrofitClient.getApiService(this).getCourts(sportKey).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.isSuccessful() && response.body() != null && response.body().has("courts")) {
                        JsonArray courts = response.body().getAsJsonArray("courts");
                        if (courts != null && courts.size() > 0) {
                            JsonObject court = courts.get(0).getAsJsonObject();

                            if (court.has("id") && !court.get("id").isJsonNull()) {
                                selectedCourtId = court.get("id").getAsInt();
                            }
                            if (court.has("name") && !court.get("name").isJsonNull()) {
                                selectedCourtName = "Golden Arena - " + court.get("name").getAsString();
                            }
                            if (court.has("price_per_hour") && !court.get("price_per_hour").isJsonNull()) {
                                selectedPricePerHour = court.get("price_per_hour").getAsInt();
                            }

                            String surface = (court.has("surface") && !court.get("surface").isJsonNull())
                                    ? court.get("surface").getAsString()
                                    : "Standar Turnamen";

                            String formattedPrice = NumberFormat.getNumberInstance(new Locale("id", "ID"))
                                    .format(selectedPricePerHour);

                            if (tvVenueName != null) tvVenueName.setText(selectedCourtName);
                            if (tvVenueMeta != null) tvVenueMeta.setText("★ 4.9 • 1.2 km • " + surface);
                            if (tvVenuePrice != null) tvVenuePrice.setText("Rp " + formattedPrice + "/jam");
                        }
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Error data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Mode Offline: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateChipStyles() {
        applyChipStyle(chipBadminton, "Badminton".equals(currentSport));
        applyChipStyle(chipFutsal, "Futsal".equals(currentSport));
        applyChipStyle(chipBasket, "Basket".equals(currentSport));
    }

    private void applyChipStyle(TextView chip, boolean active) {
        if (chip == null) return;
        chip.setBackgroundResource(active ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);
        chip.setTextColor(active ? COLOR_GREEN : COLOR_DARK);
        chip.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void updateBottomNavStyles() {
        applyNavStyle(tvNavHome, "Home".equals(currentBottomTab));
        applyNavStyle(tvNavFutsal, "Futsal".equals(currentBottomTab));
        applyNavStyle(tvNavBasket, "Basket".equals(currentBottomTab));
        applyNavStyle(tvNavProfile, "Profile".equals(currentBottomTab));
    }

    private void applyNavStyle(TextView navText, boolean active) {
        if (navText == null) return;
        navText.setTextColor(active ? COLOR_GREEN : COLOR_GRAY);
        navText.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }
}