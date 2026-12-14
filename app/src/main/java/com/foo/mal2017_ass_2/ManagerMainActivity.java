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

import com.foo.mal2017_ass_2.database.DatabaseHelper;
import com.foo.mal2017_ass_2.model.Booking;
import com.foo.mal2017_ass_2.model.Room;
import com.foo.mal2017_ass_2.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManagerMainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager sessionManager;
    private List<Room> roomList = new ArrayList<>();

    private String currentFilter = "ALL";
    private GridLayout gridRooms;
    private Spinner spinnerRoom;
    private BottomNavigationView bottomNav;
    private ScrollView viewRooms, viewBooking, viewRequests;
    private TextView tvHeaderTitle;
    private String selectedDate = "2026-12-15", startTime = "10:00", endTime = "11:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"Manager".equalsIgnoreCase(sessionManager.getUserRole())) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_manager_main);
        db = DatabaseHelper.getInstance(this);

        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        gridRooms = findViewById(R.id.gridRooms);
        spinnerRoom = findViewById(R.id.spinnerRoom);
        bottomNav = findViewById(R.id.bottomNav);
        viewRooms = findViewById(R.id.viewRoomsContainer);
        viewBooking = findViewById(R.id.viewBookingContainer);
        viewRequests = findViewById(R.id.viewRequestsContainer);

        tvHeaderTitle.setOnClickListener(v ->
                com.foo.mal2017_ass_2.utils.ProfileDialogHelper.showProfileDialog(this, sessionManager));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        setupFilters();
        setupBookingForm();
        loadRequestsFromDb();
        renderRooms();

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            viewRooms.setVisibility(id == R.id.nav_rooms ? View.VISIBLE : View.GONE);
            viewBooking.setVisibility(id == R.id.nav_new_booking ? View.VISIBLE : View.GONE);
            viewRequests.setVisibility(id == R.id.nav_requests ? View.VISIBLE : View.GONE);

            if (id == R.id.nav_rooms) {
                tvHeaderTitle.setText("All Rooms (7 Spaces)");
                renderRooms();
            } else if (id == R.id.nav_new_booking) {
                tvHeaderTitle.setText("Book a Room");
            } else {
                tvHeaderTitle.setText("Employee Requests");
                loadRequestsFromDb();
            }
            return true;
        });
    }

    private void setupFilters() {
        Button btnAll = findViewById(R.id.btnFilterAll);
        Button btnMeeting = findViewById(R.id.btnFilterMeeting);
        Button btnSeminar = findViewById(R.id.btnFilterSeminar);

        btnAll.setOnClickListener(v -> {
            currentFilter = "ALL";
            updateFilterColors(btnAll, btnMeeting, btnSeminar);
            renderRooms();
        });
        btnMeeting.setOnClickListener(v -> {
            currentFilter = "Meeting";
            updateFilterColors(btnMeeting, btnAll, btnSeminar);
            renderRooms();
        });
        btnSeminar.setOnClickListener(v -> {
            currentFilter = "Seminar";
            updateFilterColors(btnSeminar, btnAll, btnMeeting);
            renderRooms();
        });
    }

    private void updateFilterColors(Button active, Button b1, Button b2) {
        active.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_blue));
        b1.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.text_muted));
        b2.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.text_muted));
    }

    // READ: Load all 7 rooms from SQLite
    private void renderRooms() {
        roomList = db.getAllRooms();
        gridRooms.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < roomList.size(); i++) {
            Room room = roomList.get(i);
            if (!"ALL".equals(currentFilter) && !room.getType().equalsIgnoreCase(currentFilter)) {
                continue;
            }

            View card = inflater.inflate(R.layout.item_room_card, gridRooms, false);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            card.setLayoutParams(params);

            ((TextView) card.findViewById(R.id.tvRoomName)).setText(room.getName());
            ((TextView) card.findViewById(R.id.tvRoomMeta)).setText(
                    room.getType() + " Room • Capacity: " + room.getCapacity());

            TextView badge = card.findViewById(R.id.tvStatusBadge);
            Button btnAction = card.findViewById(R.id.btnRoomAction);
            boolean isBooked = "Booked".equalsIgnoreCase(room.getStatus());

            if (isBooked) {
                badge.setText("Booked");
                badge.setBackgroundColor(ContextCompat.getColor(this, R.color.booked_bg));
                badge.setTextColor(ContextCompat.getColor(this, R.color.booked_text));
                btnAction.setText("Details");
                btnAction.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.text_muted));
                btnAction.setOnClickListener(v -> showBookingDetailsDialog(room));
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

    private void showBookingDetailsDialog(Room room) {
        Booking activeBooking = db.getApprovedBookingForRoom(room.getName());
        String details = (activeBooking != null)
                ? "Booked by: " + activeBooking.getUserName() +
                "\nDate: " + activeBooking.getDate() +
                "\nTime: " + activeBooking.getStartTime() + " - " + activeBooking.getEndTime()
                : "Status: Booked (Current session)";

        new AlertDialog.Builder(this)
                .setTitle(room.getName() + " - Booking Details")
                .setMessage(details)
                .setNegativeButton("Close", null)
                .setPositiveButton("Cancel Booking", (d, w) -> confirmCancelDialog(room, activeBooking))
                .show();
    }

    // DELETE: Cancel booking in SQLite and reset room to Vacant
    private void confirmCancelDialog(Room room, Booking booking) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel this booking?")
                .setMessage("This will release " + room.getName() + " back to Vacant status.")
                .setNegativeButton("No", null)
                .setPositiveButton("Yes, Cancel", (d, w) -> {
                    if (booking != null) {
                        db.deleteBooking(booking.getId(), room.getName());
                    } else {
                        db.updateRoomStatus(room.getName(), "Vacant");
                    }
                    renderRooms();
                    Toast.makeText(this, room.getName() + " booking cancelled", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    // CREATE: Book a room with SQLite overlap validation
    private void setupBookingForm() {
        roomList = db.getAllRooms();
        List<String> names = new ArrayList<>();
        for (Room r : roomList) {
            names.add(r.getName() + " (" + r.getType() + ")");
        }
        spinnerRoom.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        Button btnDate = findViewById(R.id.btnPickDate);
        Button btnStart = findViewById(R.id.btnStartTime);
        Button btnEnd = findViewById(R.id.btnEndTime);
        RadioGroup rgFor = findViewById(R.id.rgBookingFor);
        LinearLayout layoutUserId = findViewById(R.id.layoutUserId);
        EditText etTargetUser = findViewById(R.id.etTargetUser);

        btnDate.setText("Date: " + selectedDate);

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

        rgFor.setOnCheckedChangeListener((group, checkedId) ->
                layoutUserId.setVisibility(checkedId == R.id.rbOther ? View.VISIBLE : View.GONE));

        findViewById(R.id.btnConfirmBooking).setOnClickListener(v -> {
            if (startTime.compareTo(endTime) >= 0) {
                Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
                return;
            }

            Room chosen = roomList.get(spinnerRoom.getSelectedItemPosition());
            boolean isOther = rgFor.getCheckedRadioButtonId() == R.id.rbOther;
            String who = isOther ? etTargetUser.getText().toString().trim() : sessionManager.getUserName();

            if (isOther && who.isEmpty()) {
                Toast.makeText(this, "Please enter Employee Name or ID", Toast.LENGTH_SHORT).show();
                return;
            }

            long rowId = db.addBooking(
                    chosen.getName(),
                    sessionManager.getUserEmail(),
                    who,
                    selectedDate,
                    startTime,
                    endTime,
                    "BOOKING",
                    "Approved",
                    "Booked by Manager"
            );

            if (rowId == -1) {
                Toast.makeText(this, "Overlap prevented: " + chosen.getName() + " is already booked for that slot!", Toast.LENGTH_LONG).show();
                return;
            }

            etTargetUser.setText("");
            renderRooms();
            Toast.makeText(this, "Booking confirmed for " + chosen.getName(), Toast.LENGTH_SHORT).show();
            bottomNav.setSelectedItemId(R.id.nav_rooms);
        });
    }

    // READ & UPDATE: Load pending employee requests from SQLite
    private void loadRequestsFromDb() {
        LinearLayout list = findViewById(R.id.requestsListLayout);
        list.removeAllViews();

        List<Booking> pending = db.getPendingRequests();
        if (pending.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No pending employee requests.");
            empty.setPadding(16, 24, 16, 24);
            list.addView(empty);
            return;
        }

        for (Booking req : pending) {
            View card = LayoutInflater.from(this).inflate(R.layout.item_request_card, list, false);
            ((TextView) card.findViewById(R.id.tvRequestType)).setText(req.getRequestType() + " REQUEST");
            ((TextView) card.findViewById(R.id.tvRequestEmployee)).setText(req.getUserName() + " • " + req.getRoomName());
            ((TextView) card.findViewById(R.id.tvRequestTime)).setText(
                    req.getDate() + " • " + req.getStartTime() + " - " + req.getEndTime());

            card.findViewById(R.id.btnApprove).setOnClickListener(v -> {
                if ("CANCELLATION".equalsIgnoreCase(req.getRequestType())) {
                    db.updateBookingStatus(req.getId(), req.getRoomName(), "Cancelled");
                    Toast.makeText(this, "Cancellation Approved (" + req.getRoomName() + " now Vacant)", Toast.LENGTH_SHORT).show();
                } else {
                    db.updateBookingStatus(req.getId(), req.getRoomName(), "Approved");
                    Toast.makeText(this, "Booking Request Approved", Toast.LENGTH_SHORT).show();
                }
                loadRequestsFromDb();
                renderRooms();
            });

            card.findViewById(R.id.btnReject).setOnClickListener(v -> {
                if ("CANCELLATION".equalsIgnoreCase(req.getRequestType())) {
                    db.updateBookingStatus(req.getId(), req.getRoomName(), "Approved");
                } else {
                    db.updateBookingStatus(req.getId(), req.getRoomName(), "Rejected");
                }
                Toast.makeText(this, "Request Rejected", Toast.LENGTH_SHORT).show();
                loadRequestsFromDb();
            });

            list.addView(card);
        }
    }
}