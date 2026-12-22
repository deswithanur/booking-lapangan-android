package com.example.sportbookingapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TicketActivity extends AppCompatActivity {

    private String bookingId = "#BK-GA2212";
    private String venueName = "Golden Arena Badminton";
    private String scheduleText = "Selasa, 22 Des 2026 • 18:00 - 20:00";
    private String courtText = "Lapangan 2 (Karpet)";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Green Area");
        }
        setTitle("Green Area");

        Intent incoming = getIntent();
        if (incoming != null) {
            String id = incoming.getStringExtra("booking_id");
            String venue = incoming.getStringExtra("venue_name");
            String schedule = incoming.getStringExtra("schedule_text");
            String court = incoming.getStringExtra("court_text");

            if (id != null && !id.trim().isEmpty()) bookingId = id.trim();
            if (venue != null && !venue.trim().isEmpty()) venueName = venue.trim();
            if (schedule != null && !schedule.trim().isEmpty()) scheduleText = schedule.trim();
            if (court != null && !court.trim().isEmpty()) courtText = court.trim();
        }

        ImageButton btnBack = findViewById(R.id.btnTicketBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        TextView tvTitle = findViewById(R.id.tvTicketVenueTitle);
        TextView tvBookingId = findViewById(R.id.tvTicketBookingId);
        TextView tvSchedule = findViewById(R.id.tvTicketSchedule);
        TextView tvCourt = findViewById(R.id.tvTicketCourt);

        if (tvTitle != null) tvTitle.setText(venueName);
        if (tvBookingId != null) tvBookingId.setText("Booking ID: " + bookingId);
        if (tvSchedule != null) tvSchedule.setText("📅  " + scheduleText);
        if (tvCourt != null) tvCourt.setText("🏸  " + courtText);

        Button btnDirections = findViewById(R.id.btnDirections);
        if (btnDirections != null) {
            btnDirections.setOnClickListener(v -> {
                Uri mapUri = Uri.parse("geo:0,0?q=Jl.+Jenderal+Sudirman+No.+128,+Pekanbaru,+Riau");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, mapUri);
                try {
                    startActivity(mapIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Aplikasi peta tidak tersedia", Toast.LENGTH_SHORT).show();
                }
            });
        }

        Button btnCallVenue = findViewById(R.id.btnCallVenue);
        if (btnCallVenue != null) {
            btnCallVenue.setOnClickListener(v -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:0761123456"));
                try {
                    startActivity(dialIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Tidak dapat membuka panggilan", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}