package com.foo.mal2017_ass_2;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.foo.mal2017_ass_2.database.DatabaseHelper;
import com.foo.mal2017_ass_2.model.Booking;
import com.foo.mal2017_ass_2.model.Room;
import com.foo.mal2017_ass_2.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Locale;

public class EmployeeMainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager sessionManager;

    private TextView tvHeaderTitle, tvAvailableCount;
    private ScrollView viewFind, viewBookings;
    private LinearLayout availableRoomsList, myBookingsList;
    private BottomNavigationView bottomNav;

    private String selectedDate = "2026-12-15";
    private String startTime = "10:00";
    private String endTime = "11:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"Employee".equalsIgnoreCase(sessionManager.getUserRole())) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_employee_main);
        db = DatabaseHelper.getInstance(this);

        tvHeaderTitle = findViewById(R.id.tvEmpHeaderTitle);
        tvAvailableCount = findViewById(R.id.tvEmpAvailableCount);
        viewFind = findViewById(R.id.viewEmpFindContainer);
        viewBookings = findViewById(R.id.viewEmpBookingsContainer);
        availableRoomsList = findViewById(R.id.empAvailableRoomsList);
        myBookingsList = findViewById(R.id.empMyBookingsList);
        bottomNav = findViewById(R.id.empBottomNav);

        tvHeaderTitle.setOnClickListener(v ->
                com.foo.mal2017_ass_2.utils.ProfileDialogHelper.showProfileDialog(this, sessionManager));

        findViewById(R.id.btnEmpLogout).setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        setupDateTimeFilters();
        loadAvailableRooms();

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_emp_find_room) {
                viewFind.setVisibility(View.VISIBLE);
                viewBookings.setVisibility(View.GONE);
                tvHeaderTitle.setText("Find a Room");
                loadAvailableRooms();
                return true;
            } else if (id == R.id.nav_emp_my_bookings) {
                viewFind.setVisibility(View.GONE);
                viewBookings.setVisibility(View.VISIBLE);
                tvHeaderTitle.setText("My Bookings");
                loadMyBookings();
                return true;
            }
            return false;
        });
    }

    private void setupDateTimeFilters() {
        Button btnDate = findViewById(R.id.btnEmpPickDate);
        Button btnStart = findViewById(R.id.btnEmpStartTime);
        Button btnEnd = findViewById(R.id.btnEmpEndTime);
        Button btnApply = findViewById(R.id.btnEmpApplyFilter);

        btnDate.setOnClickListener(v -> new DatePickerDialog(this, (view, y, m, d) -> {
            selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d);
            btnDate.setText("Date: " + selectedDate);
        }, 2026, 11, 15).show());

        btnStart.setOnClickListener(v -> new TimePickerDialog(this, (view, h, min) -> {
            startTime = String.format(Locale.getDefault(), "%02d:%02d", h, min);
            btnStart.setText("Start: " + startTime);
        }, 10, 0, true).show());

        btnEnd.setOnClickListener(v -> new TimePickerDialog(this, (view, h, min) -> {
            endTime = String.format(Locale.getDefault(), "%02d:%02d", h, min);
            btnEnd.setText("End: " + endTime);
        }, 11, 0, true).show());

        btnApply.setOnClickListener(v -> {
            if (startTime.compareTo(endTime) >= 0) {
                Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
                return;
            }
            loadAvailableRooms();
        });
    }

    // READ: Show ONLY rooms available for selected date & time
    private void loadAvailableRooms() {
        availableRoomsList.removeAllViews();
        List<Room> available = db.getAvailableRooms(selectedDate, startTime, endTime);
        tvAvailableCount.setText("Available Rooms (" + available.size() + " spaces open)");

        if (available.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No rooms available for this date and time slot.");
            empty.setPadding(8, 24, 8, 24);
            availableRoomsList.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Room room : available) {
            View card = inflater.inflate(R.layout.item_room_card, availableRoomsList, false);
            ((TextView) card.findViewById(R.id.tvRoomName)).setText(room.getName());
            ((TextView) card.findViewById(R.id.tvRoomMeta)).setText(
                    room.getType() + " Room • Capacity: " + room.getCapacity());

            TextView badge = card.findViewById(R.id.tvStatusBadge);
            badge.setText("Available");
            badge.setBackgroundColor(ContextCompat.getColor(this, R.color.vacant_bg));
            badge.setTextColor(ContextCompat.getColor(this, R.color.vacant_text));

            Button btnRequest = card.findViewById(R.id.btnRoomAction);
            btnRequest.setText("Request");
            btnRequest.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_blue));
            btnRequest.setOnClickListener(v -> showRequestBookingDialog(room));

            availableRoomsList.addView(card);
        }
    }

    // CREATE: Submit a Pending booking request for Manager approval
    private void showRequestBookingDialog(Room room) {
        EditText etNotes = new EditText(this);
        etNotes.setHint("Optional notes / purpose (e.g., Project meeting)");
        etNotes.setPadding(40, 24, 40, 24);

        new AlertDialog.Builder(this)
                .setTitle("Request " + room.getName())
                .setMessage("Date: " + selectedDate + "\nTime: " + startTime + " - " + endTime +
                        "\n\nYour request will be sent to a Manager for approval.")
                .setView(etNotes)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Submit Request", (d, w) -> {
                    String notes = etNotes.getText().toString().trim();
                    if (notes.isEmpty()) notes = "Standard room booking";

                    long id = db.addBooking(
                            room.getName(),
                            sessionManager.getUserEmail(),
                            sessionManager.getUserName(),
                            selectedDate,
                            startTime,
                            endTime,
                            "BOOKING",
                            "Pending",
                            notes
                    );

                    if (id == -1) {
                        Toast.makeText(this, "Slot just became unavailable. Please pick another time.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Booking request submitted (Status: Pending)", Toast.LENGTH_SHORT).show();
                        bottomNav.setSelectedItemId(R.id.nav_emp_my_bookings);
                    }
                })
                .show();
    }

    // READ: Display Employee's personal bookings with status badges
    private void loadMyBookings() {
        myBookingsList.removeAllViews();
        List<Booking> bookings = db.getBookingsByUser(sessionManager.getUserEmail());

        if (bookings.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("You have no bookings yet. Go to Find Room to request a space.");
            empty.setPadding(8, 24, 8, 24);
            myBookingsList.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Booking b : bookings) {
            View card = inflater.inflate(R.layout.item_employee_booking_card, myBookingsList, false);
            ((TextView) card.findViewById(R.id.tvEmpBookingRoom)).setText(b.getRoomName());
            ((TextView) card.findViewById(R.id.tvEmpBookingDateTime)).setText(
                    b.getDate() + " • " + b.getStartTime() + " - " + b.getEndTime());
            ((TextView) card.findViewById(R.id.tvEmpBookingNotes)).setText("Notes: " + b.getNotes());

            TextView tvStatus = card.findViewById(R.id.tvEmpBookingStatus);
            Button btnCancel = card.findViewById(R.id.btnEmpCancelBooking);
            String status = b.getStatus();
            tvStatus.setText(status);

            if ("Approved".equalsIgnoreCase(status)) {
                tvStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.vacant_bg));
                tvStatus.setTextColor(ContextCompat.getColor(this, R.color.vacant_text));
                btnCancel.setVisibility(View.VISIBLE);
            } else if ("Rejected".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
                tvStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.booked_bg));
                tvStatus.setTextColor(ContextCompat.getColor(this, R.color.booked_text));
                btnCancel.setVisibility(View.GONE);
            } else {
                // Pending
                tvStatus.setBackgroundColor(Color.parseColor("#FEF3C7"));
                tvStatus.setTextColor(Color.parseColor("#B45309"));
                btnCancel.setVisibility(View.VISIBLE);
            }

            btnCancel.setOnClickListener(v -> confirmCancelEmployeeBooking(b));
            myBookingsList.addView(card);
        }
    }

    // UPDATE / CANCEL: Employee cancels their own booking
    private void confirmCancelEmployeeBooking(Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm cancellation?")
                .setMessage("Cancel your reservation for " + booking.getRoomName() +
                        " on " + booking.getDate() + "?")
                .setNegativeButton("No", null)
                .setPositiveButton("Yes, Cancel", (d, w) -> {
                    db.updateBookingStatus(booking.getId(), booking.getRoomName(), "Cancelled");
                    Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show();
                    loadMyBookings();
                })
                .show();
    }
}