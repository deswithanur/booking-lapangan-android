package com.example.sportbookingapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class PaymentSuccessActivity extends AppCompatActivity {

    private String bookingId = "GA-22122601";
    private String venueName = "Golden Arena - Lapangan 2";
    private String scheduleText = "Selasa, 22 Des • 18:00 - 20:00";
    private int totalAmount = 282000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Green Area");
        }
        setTitle("Green Area");

        Intent incoming = getIntent();
        if (incoming != null) {
            totalAmount = incoming.getIntExtra("total_amount", 282000);
            String extraId = incoming.getStringExtra("booking_id");
            String extraVenue = incoming.getStringExtra("venue_name");
            String extraSchedule = incoming.getStringExtra("schedule_text");

            if (extraId != null && !extraId.trim().isEmpty()) {
                bookingId = extraId.trim();
            }
            if (extraVenue != null && !extraVenue.trim().isEmpty()) {
                venueName = extraVenue.trim();
            }
            if (extraSchedule != null && !extraSchedule.trim().isEmpty()) {
                scheduleText = extraSchedule.trim();
            }
        }

        TextView tvSuccessAmount = findViewById(R.id.tvSuccessAmount);
        TextView tvBookingId = findViewById(R.id.tvBookingId);
        TextView tvBookingVenue = findViewById(R.id.tvBookingVenue);
        TextView tvBookingSchedule = findViewById(R.id.tvBookingSchedule);
        TextView tvMatchStatus = findViewById(R.id.tvMatchStatus);
        Switch swPublicMatch = findViewById(R.id.swPublicMatch);
        ImageView ivQrCode = findViewById(R.id.ivQrCode);

        String formattedAmount = formatRupiah(totalAmount);

        if (tvSuccessAmount != null) {
            tvSuccessAmount.setText("Transaksi " + formattedAmount + "\nSukses");
        }
        if (tvBookingId != null) {
            tvBookingId.setText("ID Booking: " + bookingId);
        }
        if (tvBookingVenue != null) {
            tvBookingVenue.setText(venueName);
        }
        if (tvBookingSchedule != null) {
            tvBookingSchedule.setText(scheduleText);
        }
        if (ivQrCode != null) {
            ivQrCode.setImageBitmap(createQrPatternBitmap(bookingId + "|" + venueName, 21));
        }

        if (swPublicMatch != null) {
            swPublicMatch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (tvMatchStatus != null) {
                    if (isChecked) {
                        tvMatchStatus.setText("Butuh 2 pemain lagi (Ganda Putra/Campuran)");
                    } else {
                        tvMatchStatus.setText("Slot privat • Khusus teman yang diundang");
                    }
                }
                Toast.makeText(
                        this,
                        isChecked ? "Slot publik dibuka untuk matchmaking" : "Matchmaking dinonaktifkan",
                        Toast.LENGTH_SHORT
                ).show();
            });
        }

        Button btnShareWhatsApp = findViewById(R.id.btnShareWhatsApp);
        if (btnShareWhatsApp != null) {
            btnShareWhatsApp.setOnClickListener(v -> shareInviteMessage(true));
        }

        Button btnInviteFriend = findViewById(R.id.btnInviteFriend);
        if (btnInviteFriend != null) {
            btnInviteFriend.setOnClickListener(v -> {
                copyInviteToClipboard();
                shareInviteMessage(false);
            });
        }

        Button btnViewTicket = findViewById(R.id.btnViewTicket);
        if (btnViewTicket != null) {
            btnViewTicket.setOnClickListener(v -> {
                Intent ticketIntent = new Intent(PaymentSuccessActivity.this, TicketActivity.class);
                String formattedBookingId = bookingId.startsWith("#BK-") ? bookingId : "#BK-" + bookingId;
                ticketIntent.putExtra("booking_id", formattedBookingId);
                ticketIntent.putExtra("venue_name", venueName);
                ticketIntent.putExtra("schedule_text", scheduleText);
                ticketIntent.putExtra("court_text", "Lapangan 2 (Karpet)");
                startActivity(ticketIntent);
            });
        }
    }

    private Bitmap createQrPatternBitmap(String payload, int modules) {
        int cellSize = 10;
        int size = modules * cellSize;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        Paint paint = new Paint();
        paint.setColor(Color.parseColor("#111827"));
        paint.setStyle(Paint.Style.FILL);

        // Finder pattern di 3 sudut (kiri atas, kanan atas, kiri bawah)
        drawFinderPattern(canvas, paint, 0, 0, cellSize);
        drawFinderPattern(canvas, paint, (modules - 7) * cellSize, 0, cellSize);
        drawFinderPattern(canvas, paint, 0, (modules - 7) * cellSize, cellSize);

        // Pola blok deterministik dari ID booking
        int hash = payload.hashCode();
        for (int r = 0; r < modules; r++) {
            for (int c = 0; c < modules; c++) {
                if (isFinderArea(r, c, modules)) continue;
                int mix = (r * 31 + c * 17) ^ hash;
                if ((mix & 1) == 0 && ((r + c) % 3 != 0)) {
                    canvas.drawRect(
                            c * cellSize,
                            r * cellSize,
                            (c + 1) * cellSize,
                            (r + 1) * cellSize,
                            paint
                    );
                }
            }
        }
        return bitmap;
    }

    private void drawFinderPattern(Canvas canvas, Paint paint, int x, int y, int cellSize) {
        int outer = 7 * cellSize;
        canvas.drawRect(x, y, x + outer, y + outer, paint);

        paint.setColor(Color.WHITE);
        canvas.drawRect(x + cellSize, y + cellSize, x + outer - cellSize, y + outer - cellSize, paint);

        paint.setColor(Color.parseColor("#111827"));
        canvas.drawRect(x + 2 * cellSize, y + 2 * cellSize, x + outer - 2 * cellSize, y + outer - 2 * cellSize, paint);
    }

    private boolean isFinderArea(int r, int c, int modules) {
        boolean topLeft = r < 8 && c < 8;
        boolean topRight = r < 8 && c >= modules - 8;
        boolean bottomLeft = r >= modules - 8 && c < 8;
        return topLeft || topRight || bottomLeft;
    }

    private String buildInviteMessage() {
        return "Main badminton yuk! Booking " + venueName
                + " (" + scheduleText + "), ID: " + bookingId
                + ". Masih butuh 2 pemain.";
    }

    private void shareInviteMessage(boolean preferWhatsApp) {
        String message = buildInviteMessage();

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, message);

        if (preferWhatsApp) {
            shareIntent.setPackage("com.whatsapp");
            try {
                startActivity(shareIntent);
                return;
            } catch (Exception ignored) {
                // Fallback ke chooser umum jika WhatsApp tidak terpasang
            }
        }

        Intent chooser = Intent.createChooser(shareIntent, "Bagikan Undangan");
        try {
            startActivity(chooser);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membagikan undangan", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyInviteToClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Undangan Mabar", buildInviteMessage());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Link/teks undangan disalin ke clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatRupiah(int amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
        symbols.setGroupingSeparator('.');
        symbols.setMonetaryDecimalSeparator(',');

        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        return "Rp " + formatter.format(Math.max(0, amount));
    }
}