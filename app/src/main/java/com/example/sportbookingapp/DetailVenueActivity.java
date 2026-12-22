package com.example.sportbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetailVenueActivity extends AppCompatActivity {

    private static final int PRICE_PER_HOUR = 120000;
    private static final int SERVICE_FEE = 2000;

    private int selectedCourt = 2;
    private final List<TimeSlot> slotList = new ArrayList<>();
    private TimeSlotAdapter adapter;

    private View layoutDetailView;
    private View layoutConfirmView;

    private TextView tvSelectedSummary;
    private TextView tvTotalPrice;

    private CheckBox cbRaket;
    private CheckBox cbCock;
    private CheckBox cbRompi;
    private Switch swSplitBill;
    private TextView tvSplitInfo;
    private TextView tvLabelCourtFee;
    private TextView tvCourtFee;
    private TextView tvAddonFee;
    private TextView tvConfirmTotal;
    private TextView tvConfirmVenue;
    private TextView tvConfirmTime;
    private Spinner spPaymentMethod;
    private Button btnPayNow;

    private int splitMembers = 4;
    private String selectedPaymentMethod = "QRIS Instan";
    private final String[] paymentMethods = {
            "QRIS Instan",
            "DANA • Saldo Rp 350.000",
            "OVO • Saldo Rp 200.000",
            "GoPay • Saldo Rp 180.000",
            "Transfer Bank BCA"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_venue);
        setTitle("GoldenArea");

        layoutDetailView = findViewById(R.id.layoutDetailView);
        layoutConfirmView = findViewById(R.id.layoutConfirmView);

        tvSelectedSummary = findViewById(R.id.tvSelectedSummary);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        setupCourtSelection();
        setupSlots();
        setupConfirmSection();

        Button btnBookNow = findViewById(R.id.btnBookNow);
        if (btnBookNow != null) {
            btnBookNow.setOnClickListener(v -> openConfirmView());
        }
    }

    private void setupCourtSelection() {
        LinearLayout c1 = findViewById(R.id.court1);
        LinearLayout c2 = findViewById(R.id.court2);
        LinearLayout c3 = findViewById(R.id.court3);

        Runnable refresh = () -> {
            if (c1 != null) c1.setBackgroundResource(selectedCourt == 1 ? R.drawable.bg_card_selected : R.drawable.bg_slot_available);
            if (c2 != null) c2.setBackgroundResource(selectedCourt == 2 ? R.drawable.bg_card_selected : R.drawable.bg_slot_available);
            if (c3 != null) c3.setBackgroundResource(selectedCourt == 3 ? R.drawable.bg_card_selected : R.drawable.bg_slot_available);
            updateDetailSummary();
        };

        if (c1 != null) c1.setOnClickListener(v -> { selectedCourt = 1; refresh.run(); });
        if (c2 != null) c2.setOnClickListener(v -> { selectedCourt = 2; refresh.run(); });
        if (c3 != null) c3.setOnClickListener(v -> { selectedCourt = 3; refresh.run(); });
    }

    private void setupSlots() {
        slotList.clear();
        slotList.add(new TimeSlot("08:00", PRICE_PER_HOUR, TimeSlot.Status.AVAILABLE));
        slotList.add(new TimeSlot("09:00", PRICE_PER_HOUR, TimeSlot.Status.AVAILABLE));
        slotList.add(new TimeSlot("10:00", PRICE_PER_HOUR, TimeSlot.Status.BOOKED));
        slotList.add(new TimeSlot("14:00", PRICE_PER_HOUR, TimeSlot.Status.AVAILABLE));
        slotList.add(new TimeSlot("15:00", PRICE_PER_HOUR, TimeSlot.Status.AVAILABLE));
        slotList.add(new TimeSlot("16:00", PRICE_PER_HOUR, TimeSlot.Status.BOOKED));
        slotList.add(new TimeSlot("18:00", PRICE_PER_HOUR, TimeSlot.Status.SELECTED));
        slotList.add(new TimeSlot("19:00", PRICE_PER_HOUR, TimeSlot.Status.SELECTED));
        slotList.add(new TimeSlot("20:00", PRICE_PER_HOUR, TimeSlot.Status.BOOKED));
        slotList.add(new TimeSlot("21:00", PRICE_PER_HOUR, TimeSlot.Status.AVAILABLE));
        slotList.add(new TimeSlot("22:00", PRICE_PER_HOUR, TimeSlot.Status.AVAILABLE));

        GridView gridSlots = findViewById(R.id.gridSlots);
        adapter = new TimeSlotAdapter(this, slotList);
        if (gridSlots != null) {
            gridSlots.setAdapter(adapter);

            gridSlots.setOnItemClickListener((parent, view, position, id) -> {
                TimeSlot slot = slotList.get(position);
                if (slot.getStatus() == TimeSlot.Status.BOOKED) {
                    Toast.makeText(this, "Jam " + slot.getTimeLabel() + " sudah terisi", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (slot.getStatus() == TimeSlot.Status.SELECTED) {
                    slot.setStatus(TimeSlot.Status.AVAILABLE);
                } else {
                    slot.setStatus(TimeSlot.Status.SELECTED);
                }
                adapter.notifyDataSetChanged();
                updateDetailSummary();
            });
        }

        updateDetailSummary();
    }

    private void setupConfirmSection() {
        ImageButton btnConfirmBack = findViewById(R.id.btnConfirmBack);
        if (btnConfirmBack != null) {
            btnConfirmBack.setOnClickListener(v -> showDetailView());
        }

        cbRaket = findViewById(R.id.cbRaket);
        cbCock = findViewById(R.id.cbCock);
        cbRompi = findViewById(R.id.cbRompi);
        swSplitBill = findViewById(R.id.swSplitBill);
        tvSplitInfo = findViewById(R.id.tvSplitInfo);
        tvLabelCourtFee = findViewById(R.id.tvLabelCourtFee);
        tvCourtFee = findViewById(R.id.tvCourtFee);
        tvAddonFee = findViewById(R.id.tvAddonFee);
        tvConfirmTotal = findViewById(R.id.tvConfirmTotal);
        tvConfirmVenue = findViewById(R.id.tvConfirmVenue);
        tvConfirmTime = findViewById(R.id.tvConfirmTime);
        spPaymentMethod = findViewById(R.id.spPaymentMethod);
        btnPayNow = findViewById(R.id.btnPayNow);

        setupPaymentDropdown();

        View.OnClickListener recalc = v -> updateConfirmSummary();
        if (cbRaket != null) cbRaket.setOnClickListener(recalc);
        if (cbCock != null) cbCock.setOnClickListener(recalc);
        if (cbRompi != null) cbRompi.setOnClickListener(recalc);
        if (swSplitBill != null) swSplitBill.setOnCheckedChangeListener((buttonView, isChecked) -> updateConfirmSummary());

        TextView btnAddMember = findViewById(R.id.btnAddMember);
        if (btnAddMember != null) {
            btnAddMember.setOnClickListener(v -> {
                splitMembers = (splitMembers >= 8) ? 2 : splitMembers + 1;
                Toast.makeText(this, "Jumlah patungan: " + splitMembers + " orang", Toast.LENGTH_SHORT).show();
                updateConfirmSummary();
            });
        }

        if (btnPayNow != null) {
            btnPayNow.setOnClickListener(v -> {
                int total = calculateTotal();
                Intent intent = new Intent(DetailVenueActivity.this, PaymentSuccessActivity.class);
                intent.putExtra("total_amount", total);
                intent.putExtra("venue_name", "Golden Arena - Lapangan " + selectedCourt);
                intent.putExtra("schedule_text", "Selasa, 22 Des • " + getSelectedCount() + " Jam");
                intent.putExtra("payment_method", selectedPaymentMethod);
                startActivity(intent);
            });
        }
    }

    private void setupPaymentDropdown() {
        if (spPaymentMethod == null) return;

        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                paymentMethods
        );
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPaymentMethod.setAdapter(paymentAdapter);
        spPaymentMethod.setSelection(0);

        spPaymentMethod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPaymentMethod = paymentMethods[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void openConfirmView() {
        int hours = getSelectedCount();
        if (hours == 0) {
            Toast.makeText(this, "Pilih minimal 1 jam terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (tvConfirmVenue != null) {
            tvConfirmVenue.setText("Golden Arena - Lapangan " + selectedCourt + " (Badminton)");
        }
        if (tvConfirmTime != null) {
            tvConfirmTime.setText("Jadwal pilihan (" + hours + " Jam)");
        }
        updateConfirmSummary();

        if (layoutDetailView != null) layoutDetailView.setVisibility(View.GONE);
        if (layoutConfirmView != null) layoutConfirmView.setVisibility(View.VISIBLE);
    }

    private void showDetailView() {
        if (layoutConfirmView != null) layoutConfirmView.setVisibility(View.GONE);
        if (layoutDetailView != null) layoutDetailView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (layoutConfirmView != null && layoutConfirmView.getVisibility() == View.VISIBLE) {
            showDetailView();
        } else {
            super.onBackPressed();
        }
    }

    private int getSelectedCount() {
        int count = 0;
        for (TimeSlot slot : slotList) {
            if (slot.getStatus() == TimeSlot.Status.SELECTED) {
                count++;
            }
        }
        return count;
    }

    private int calculateAddon() {
        int addon = 0;
        if (cbRaket != null && cbRaket.isChecked()) addon += 30000;
        if (cbCock != null && cbCock.isChecked()) addon += 10000;
        if (cbRompi != null && cbRompi.isChecked()) addon += 10000;
        return addon;
    }

    private int calculateTotal() {
        int courtFee = getSelectedCount() * PRICE_PER_HOUR;
        return courtFee + calculateAddon() + SERVICE_FEE;
    }

    private void updateDetailSummary() {
        int hours = getSelectedCount();
        int total = hours * PRICE_PER_HOUR;
        if (tvSelectedSummary != null) {
            tvSelectedSummary.setText(hours + " Jam dipilih (Lap. " + selectedCourt + ")");
        }
        if (tvTotalPrice != null) {
            tvTotalPrice.setText(formatRupiah(total));
        }
    }

    private void updateConfirmSummary() {
        int hours = getSelectedCount();
        int courtFee = hours * PRICE_PER_HOUR;
        int addonFee = calculateAddon();
        int total = courtFee + addonFee + SERVICE_FEE;

        if (tvLabelCourtFee != null) tvLabelCourtFee.setText("Sewa Lapangan (" + hours + " Jam)");
        if (tvCourtFee != null) tvCourtFee.setText(formatRupiah(courtFee));
        if (tvAddonFee != null) tvAddonFee.setText(formatRupiah(addonFee));
        if (tvConfirmTotal != null) tvConfirmTotal.setText(formatRupiah(total));
        if (btnPayNow != null) btnPayNow.setText("Bayar " + formatRupiah(total));

        if (tvSplitInfo != null && swSplitBill != null) {
            if (swSplitBill.isChecked()) {
                int perPerson = total / Math.max(1, splitMembers);
                tvSplitInfo.setText("Aktifkan Patungan (Split Bill) • " + splitMembers + " Orang (" + formatRupiah(perPerson) + " / orang)");
            } else {
                tvSplitInfo.setText("Patungan nonaktif • Bayar penuh sendiri");
            }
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