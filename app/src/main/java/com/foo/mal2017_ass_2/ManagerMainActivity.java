package com.foo.mal2017_ass_2;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManagerMainActivity extends AppCompatActivity {

    static class Space {
        String name, type, bookedInfo;
        int capacity;
        boolean booked;
        Space(String name, String type, int capacity, boolean booked, String bookedInfo) {
            this.name = name; this.type = type; this.capacity = capacity;
            this.booked = booked; this.bookedInfo = bookedInfo;
        }
    }

    private final List<Space> spaces = new ArrayList<>();
    private String currentFilter = "ALL";
    private GridLayout gridRooms;
    private Spinner spinnerRoom;
    private BottomNavigationView bottomNav;
    private ScrollView viewRooms, viewBooking, viewRequests;
    private TextView tvHeaderTitle;
    private String selectedDate = "03 Dec 2026", startTime = "10:00", endTime = "11:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_main);

        initSampleRooms();
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        gridRooms = findViewById(R.id.gridRooms);
        spinnerRoom = findViewById(R.id.spinnerRoom);
        bottomNav = findViewById(R.id.bottomNav);
        viewRooms = findViewById(R.id.viewRoomsContainer);
        viewBooking = findViewById(R.id.viewBookingContainer);
        viewRequests = findViewById(R.id.viewRequestsContainer);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        setupFilters();
        setupBookingForm();
        populateSampleRequests();
        renderRooms();

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            viewRooms.setVisibility(id == R.id.nav_rooms ? View.VISIBLE : View.GONE);
            viewBooking.setVisibility(id == R.id.nav_new_booking ? View.VISIBLE : View.GONE);
            viewRequests.setVisibility(id == R.id.nav_requests ? View.VISIBLE : View.GONE);
            if (id == R.id.nav_rooms) tvHeaderTitle.setText("All Rooms (7 Spaces)");
            else if (id == R.id.nav_new_booking) tvHeaderTitle.setText("Book a Room");
            else tvHeaderTitle.setText("Employee Requests");
            return true;
        });
    }

    private void initSampleRooms() {
        spaces.add(new Space("Meeting Room 1", "Meeting", 8, false, ""));
        spaces.add(new Space("Meeting Room 2", "Meeting", 8, true, "Booked by Sarah Tan (10:00 - 11:30)"));
        spaces.add(new Space("Meeting Room 3", "Meeting", 6, false, ""));
        spaces.add(new Space("Meeting Room 4", "Meeting", 10, false, ""));
        spaces.add(new Space("Meeting Room 5", "Meeting", 6, true, "Booked by Alex Wong (14:00 - 15:00)"));
        spaces.add(new Space("Seminar Room 1", "Seminar", 30, false, ""));
        spaces.add(new Space("Seminar Room 2", "Seminar", 40, true, "Booked by Manager (09:00 - 12:00)"));
    }

    private void setupFilters() {
        Button btnAll = findViewById(R.id.btnFilterAll);
        Button btnMeeting = findViewById(R.id.btnFilterMeeting);
        Button btnSeminar = findViewById(R.id.btnFilterSeminar);

        btnAll.setOnClickListener(v -> { currentFilter = "ALL"; updateFilterColors(btnAll, btnMeeting, btnSeminar); renderRooms(); });
        btnMeeting.setOnClickListener(v -> { currentFilter = "Meeting"; updateFilterColors(btnMeeting, btnAll, btnSeminar); renderRooms(); });
        btnSeminar.setOnClickListener(v -> { currentFilter = "Seminar"; updateFilterColors(btnSeminar, btnAll, btnMeeting); renderRooms(); });
    }

    private void updateFilterColors(Button active, Button b1, Button b2) {
        active.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_blue));
        b1.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.text_muted));
        b2.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.text_muted));
    }

    private void renderRooms() {
        gridRooms.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < spaces.size(); i++) {
            Space s = spaces.get(i);
            if (!currentFilter.equals("ALL") && !s.type.equals(currentFilter)) continue;

            View card = inflater.inflate(R.layout.item_room_card, gridRooms, false);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            card.setLayoutParams(params);

            ((TextView) card.findViewById(R.id.tvRoomName)).setText(s.name);
            ((TextView) card.findViewById(R.id.tvRoomMeta)).setText(s.type + " Room • Capacity: " + s.capacity);
            TextView badge = card.findViewById(R.id.tvStatusBadge);
            Button btnAction = card.findViewById(R.id.btnRoomAction);

            if (s.booked) {
                badge.setText("Booked");
                badge.setBackgroundColor(ContextCompat.getColor(this, R.color.booked_bg));
                badge.setTextColor(ContextCompat.getColor(this, R.color.booked_text));
                btnAction.setText("Details");
                btnAction.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.text_muted));
                btnAction.setOnClickListener(v -> showBookingDetailsDialog(s));
            } else {
                badge.setText("Vacant");
                badge.setBackgroundColor(ContextCompat.getColor(this, R.color.vacant_bg));
                badge.setTextColor(ContextCompat.getColor(this, R.color.vacant_text));
                btnAction.setText("Book");
                btnAction.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_blue));
                final int roomIndex = i;
                btnAction.setOnClickListener(v -> {
                    spinnerRoom.setSelection(roomIndex);
                    bottomNav.setSelectedItemId(R.id.nav_new_booking);
                });
            }
            gridRooms.addView(card);
        }
    }

    private void showBookingDetailsDialog(Space s) {
        new AlertDialog.Builder(this)
                .setTitle(s.name + " - Booking Details")
                .setMessage("Status: Booked\n" + s.bookedInfo)
                .setNegativeButton("Close", null)
                .setPositiveButton("Cancel Booking", (d, w) -> confirmCancelDialog(s))
                .show();
    }

    private void confirmCancelDialog(Space s) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel this booking?")
                .setMessage("This will release " + s.name + " back to Vacant status.")
                .setNegativeButton("No", null)
                .setPositiveButton("Yes, Cancel", (d, w) -> {
                    s.booked = false;
                    s.bookedInfo = "";
                    renderRooms();
                    Toast.makeText(this, s.name + " booking cancelled", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void setupBookingForm() {
        List<String> names = new ArrayList<>();
        for (Space s : spaces) names.add(s.name + " (" + s.type + ")");
        spinnerRoom.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        Button btnDate = findViewById(R.id.btnPickDate);
        Button btnStart = findViewById(R.id.btnStartTime);
        Button btnEnd = findViewById(R.id.btnEndTime);
        RadioGroup rgFor = findViewById(R.id.rgBookingFor);
        LinearLayout layoutUserId = findViewById(R.id.layoutUserId);
        EditText etTargetUser = findViewById(R.id.etTargetUser);

        btnDate.setOnClickListener(v -> new DatePickerDialog(this, (view, y, m, d) -> {
            selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", d, m + 1, y);
            btnDate.setText("Date: " + selectedDate);
        }, 2026, 11, 3).show());

        btnStart.setOnClickListener(v -> new TimePickerDialog(this, (view, h, min) -> {
            startTime = String.format(Locale.getDefault(), "%02d:%02d", h, min);
            btnStart.setText("Start: " + startTime);
        }, 10, 0, true).show());

        btnEnd.setOnClickListener(v -> new TimePickerDialog(this, (view, h, min) -> {
            endTime = String.format(Locale.getDefault(), "%02d:%02d", h, min);
            btnEnd.setText("End: " + endTime);
        }, 11, 0, true).show());

        rgFor.setOnCheckedChangeListener((group, checkedId) ->
                layoutUserId.setVisibility(checkedId == R.id.rbOther ? View.VISIBLE : View.GONE));

        findViewById(R.id.btnConfirmBooking).setOnClickListener(v -> {
            Space chosen = spaces.get(spinnerRoom.getSelectedItemPosition());
            if (chosen.booked) {
                Toast.makeText(this, "Overlap prevented: " + chosen.name + " is already booked!", Toast.LENGTH_LONG).show();
                return;
            }
            boolean isOther = rgFor.getCheckedRadioButtonId() == R.id.rbOther;
            String who = isOther ? etTargetUser.getText().toString().trim() : "Manager (Self)";
            if (isOther && who.isEmpty()) {
                Toast.makeText(this, "Please enter Employee Name or ID", Toast.LENGTH_SHORT).show();
                return;
            }
            chosen.booked = true;
            chosen.bookedInfo = "Booked for " + who + " (" + selectedDate + ", " + startTime + "-" + endTime + ")";
            renderRooms();
            Toast.makeText(this, "Booking confirmed for " + chosen.name, Toast.LENGTH_SHORT).show();
            bottomNav.setSelectedItemId(R.id.nav_rooms);
        });
    }

    private void populateSampleRequests() {
        LinearLayout list = findViewById(R.id.requestsListLayout);
        addRequestCard(list, "BOOKING REQUEST", "Daniel Lim • Meeting Room 3", "03 Dec 2026 • 14:00 - 15:00");
        addRequestCard(list, "CANCELLATION REQUEST", "Mei Ling • Seminar Room 1", "04 Dec 2026 • 09:00 - 10:30");
    }

    private void addRequestCard(LinearLayout parent, String type, String empRoom, String time) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_request_card, parent, false);
        ((TextView) card.findViewById(R.id.tvRequestType)).setText(type);
        ((TextView) card.findViewById(R.id.tvRequestEmployee)).setText(empRoom);
        ((TextView) card.findViewById(R.id.tvRequestTime)).setText(time);

        card.findViewById(R.id.btnApprove).setOnClickListener(v -> {
            parent.removeView(card);
            Toast.makeText(this, "Request Approved", Toast.LENGTH_SHORT).show();
        });
        card.findViewById(R.id.btnReject).setOnClickListener(v -> {
            parent.removeView(card);
            Toast.makeText(this, "Request Rejected", Toast.LENGTH_SHORT).show();
        });
        parent.addView(card);
    }
}