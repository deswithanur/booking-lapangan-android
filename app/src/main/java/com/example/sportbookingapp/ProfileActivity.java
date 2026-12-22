package com.example.sportbookingapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "green_area_prefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        setTitle("GoldenArea");

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ImageButton btnBack = findViewById(R.id.btnProfileBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        TextView tvProfileName = findViewById(R.id.tvProfileName);
        EditText etName = findViewById(R.id.etProfileName);
        EditText etPhone = findViewById(R.id.etProfilePhone);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);

        Switch swNotifBooking = findViewById(R.id.swNotifBooking);
        Switch swMatchmakingAlert = findViewById(R.id.swMatchmakingAlert);
        Switch swAutoReceipt = findViewById(R.id.swAutoReceipt);
        Button btnOpenTicket = findViewById(R.id.btnOpenTicketFromProfile);

        String savedName = prefs.getString("user_name", "Veronica");
        String savedPhone = prefs.getString("user_phone", "0812-3456-7890");

        if (tvProfileName != null) tvProfileName.setText(savedName);
        if (etName != null) etName.setText(savedName);
        if (etPhone != null) etPhone.setText(savedPhone);

        if (swNotifBooking != null) {
            swNotifBooking.setChecked(prefs.getBoolean("notif_booking", true));
            swNotifBooking.setOnCheckedChangeListener((b, checked) -> {
                prefs.edit().putBoolean("notif_booking", checked).apply();
                Toast.makeText(this, checked ? "Notifikasi jadwal aktif" : "Notifikasi jadwal mati", Toast.LENGTH_SHORT).show();
            });
        }

        if (swMatchmakingAlert != null) {
            swMatchmakingAlert.setChecked(prefs.getBoolean("notif_match", true));
            swMatchmakingAlert.setOnCheckedChangeListener((b, checked) -> {
                prefs.edit().putBoolean("notif_match", checked).apply();
                Toast.makeText(this, checked ? "Info mabar aktif" : "Info mabar mati", Toast.LENGTH_SHORT).show();
            });
        }

        if (swAutoReceipt != null) {
            swAutoReceipt.setChecked(prefs.getBoolean("auto_receipt", false));
            swAutoReceipt.setOnCheckedChangeListener((b, checked) -> {
                prefs.edit().putBoolean("auto_receipt", checked).apply();
                Toast.makeText(this, checked ? "Simpan e-tiket otomatis aktif" : "Simpan e-tiket otomatis mati", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> {
                String name = etName != null ? etName.getText().toString().trim() : "";
                String phone = etPhone != null ? etPhone.getText().toString().trim() : "";
                if (name.isEmpty()) name = "Veronica";

                prefs.edit()
                        .putString("user_name", name)
                        .putString("user_phone", phone)
                        .apply();

                if (tvProfileName != null) tvProfileName.setText(name);
                Toast.makeText(this, "Profil & pengaturan tersimpan", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnOpenTicket != null) {
            btnOpenTicket.setOnClickListener(v -> {
                Intent ticketIntent = new Intent(ProfileActivity.this, TicketActivity.class);
                startActivity(ticketIntent);
            });
        }
    }
}