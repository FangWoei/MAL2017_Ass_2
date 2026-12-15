package com.foo.mal2017_ass_2.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


import com.foo.mal2017_ass_2.model.Booking;
import com.foo.mal2017_ass_2.model.Room;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "roomly_local.db";
//    private static final int DATABASE_VERSION = 1;
    private static final int DATABASE_VERSION = 2;
    private static DatabaseHelper instance;

    // Rooms Table
    private static final String TABLE_ROOMS = "rooms";
    private static final String COL_ROOM_ID = "id";
    private static final String COL_ROOM_NAME = "name";
    private static final String COL_ROOM_TYPE = "type";
    private static final String COL_ROOM_CAPACITY = "capacity";
    private static final String COL_ROOM_STATUS = "status";

    // Bookings & Requests Table
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COL_BOOKING_ID = "id";
    private static final String COL_B_ROOM_NAME = "room_name";
    private static final String COL_B_USER_EMAIL = "user_email";
    private static final String COL_B_USER_NAME = "user_name";
    private static final String COL_B_DATE = "booking_date";
    private static final String COL_B_START = "start_time";
    private static final String COL_B_END = "end_time";
    private static final String COL_B_TYPE = "request_type";
    private static final String COL_B_STATUS = "status";
    private static final String COL_B_NOTES = "notes";

    // Singleton instance
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createRooms = "CREATE TABLE " + TABLE_ROOMS + " (" +
                COL_ROOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ROOM_NAME + " TEXT UNIQUE, " +
                COL_ROOM_TYPE + " TEXT, " +
                COL_ROOM_CAPACITY + " INTEGER, " +
                COL_ROOM_STATUS + " TEXT)";

        String createBookings = "CREATE TABLE " + TABLE_BOOKINGS + " (" +
                COL_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_B_ROOM_NAME + " TEXT, " +
                COL_B_USER_EMAIL + " TEXT, " +
                COL_B_USER_NAME + " TEXT, " +
                COL_B_DATE + " TEXT, " +
                COL_B_START + " TEXT, " +
                COL_B_END + " TEXT, " +
                COL_B_TYPE + " TEXT, " +
                COL_B_STATUS + " TEXT, " +
                COL_B_NOTES + " TEXT)";

        db.execSQL(createRooms);
        db.execSQL(createBookings);

        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT, " +
                "email TEXT UNIQUE, " +
                "contact TEXT, " +
                "password TEXT, " +
                "role TEXT)");

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // Seed 5 Meeting Rooms + 2 Seminar Rooms
        insertRoomSeed(db, "Meeting Room 1", "Meeting", 8, "Vacant");
        insertRoomSeed(db, "Meeting Room 2", "Meeting", 8, "Booked");
        insertRoomSeed(db, "Meeting Room 3", "Meeting", 6, "Vacant");
        insertRoomSeed(db, "Meeting Room 4", "Meeting", 10, "Vacant");
        insertRoomSeed(db, "Meeting Room 5", "Meeting", 6, "Booked");
        insertRoomSeed(db, "Seminar Room 1", "Seminar", 30, "Vacant");
        insertRoomSeed(db, "Seminar Room 2", "Seminar", 25, "Booked");

        // Seed sample bookings and pending requests
        insertBookingSeed(db, "Meeting Room 2", "manager@company.com", "Manager", "2026-12-15", "10:00", "11:00", "BOOKING", "Approved", "Client sync");
        insertBookingSeed(db, "Meeting Room 3", "daniel@company.com", "Daniel Lim", "2026-12-15", "14:00", "15:00", "BOOKING", "Pending", "Sprint planning");
        insertBookingSeed(db, "Seminar Room 1", "meiling@company.com", "Mei Ling", "2026-12-16", "09:00", "10:30", "CANCELLATION", "Pending", "Schedule changed");
    }

    private void insertRoomSeed(SQLiteDatabase db, String name, String type, int cap, String status) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ROOM_NAME, name);
        cv.put(COL_ROOM_TYPE, type);
        cv.put(COL_ROOM_CAPACITY, cap);
        cv.put(COL_ROOM_STATUS, status);
        db.insert(TABLE_ROOMS, null, cv);
    }

    private void insertBookingSeed(SQLiteDatabase db, String room, String email, String user,
                                   String date, String start, String end,
                                   String type, String status, String notes) {
        ContentValues cv = new ContentValues();
        cv.put(COL_B_ROOM_NAME, room);
        cv.put(COL_B_USER_EMAIL, email);
        cv.put(COL_B_USER_NAME, user);
        cv.put(COL_B_DATE, date);
        cv.put(COL_B_START, start);
        cv.put(COL_B_END, end);
        cv.put(COL_B_TYPE, type);
        cv.put(COL_B_STATUS, status);
        cv.put(COL_B_NOTES, notes);
        db.insert(TABLE_BOOKINGS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        onCreate(db);
    }

    // --- CREATE ---
    public long addBooking(String roomName, String userEmail, String userName,
                           String date, String startTime, String endTime,
                           String requestType, String status, String notes) {
        if (hasOverlappingBooking(roomName, date, startTime, endTime)) {
            return -1; // Prevent overlapping reservations
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_B_ROOM_NAME, roomName);
        cv.put(COL_B_USER_EMAIL, userEmail);
        cv.put(COL_B_USER_NAME, userName);
        cv.put(COL_B_DATE, date);
        cv.put(COL_B_START, startTime);
        cv.put(COL_B_END, endTime);
        cv.put(COL_B_TYPE, requestType);
        cv.put(COL_B_STATUS, status);
        cv.put(COL_B_NOTES, notes);

        long result = db.insert(TABLE_BOOKINGS, null, cv);
        if (result != -1 && "Approved".equalsIgnoreCase(status)) {
            updateRoomStatus(roomName, "Booked");
        }
        return result;
    }

    // --- OVERLAP CHECK ---
    public boolean hasOverlappingBooking(String roomName, String date, String startTime, String endTime) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_BOOKINGS +
                " WHERE " + COL_B_ROOM_NAME + " = ? AND " +
                COL_B_DATE + " = ? AND " +
                COL_B_STATUS + " IN ('Approved', 'Pending') AND " +
                COL_B_START + " < ? AND " + COL_B_END + " > ?";
        Cursor cursor = db.rawQuery(query, new String[]{roomName, date, endTime, startTime});
        boolean overlaps = false;
        if (cursor.moveToFirst()) {
            overlaps = cursor.getInt(0) > 0;
        }
        cursor.close();
        return overlaps;
    }

    // --- READ (Manager: All 7 Rooms) ---
    public List<Room> getAllRooms() {
        List<Room> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ROOMS, null);
        while (cursor.moveToNext()) {
            list.add(new Room(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_TYPE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_CAPACITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_STATUS))
            ));
        }
        cursor.close();
        return list;
    }

    // --- READ (Employee: Only Available Rooms for Date & Time) ---
    public List<Room> getAvailableRooms(String date, String startTime, String endTime) {
        List<Room> available = new ArrayList<>();
        for (Room room : getAllRooms()) {
            if (!hasOverlappingBooking(room.getName(), date, startTime, endTime)) {
                available.add(room);
            }
        }
        return available;
    }

    // --- READ (Manager: Pending Employee Requests) ---
    public List<Booking> getPendingRequests() {
        return queryBookings(COL_B_STATUS + " = ?", new String[]{"Pending"});
    }

    // --- READ (Employee: Personal Bookings) ---
    public List<Booking> getBookingsByUser(String userEmail) {
        return queryBookings(COL_B_USER_EMAIL + " = ?", new String[]{userEmail});
    }

    private List<Booking> queryBookings(String selection, String[] args) {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKINGS, null, selection, args, null, null, COL_BOOKING_ID + " DESC");
        while (cursor.moveToNext()) {
            list.add(new Booking(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_ROOM_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_START)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_END)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_TYPE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_STATUS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_B_NOTES))
            ));
        }
        cursor.close();
        return list;
    }

    // --- UPDATE (Approve / Reject Request & Update Room Status) ---
    public void updateBookingStatus(int bookingId, String roomName, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_B_STATUS, newStatus);
        db.update(TABLE_BOOKINGS, cv, COL_BOOKING_ID + " = ?", new String[]{String.valueOf(bookingId)});

        if ("Approved".equalsIgnoreCase(newStatus)) {
            updateRoomStatus(roomName, "Booked");
        } else if ("Cancelled".equalsIgnoreCase(newStatus)) {
            updateRoomStatus(roomName, "Vacant");
        }
    }

    public void updateRoomStatus(String roomName, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ROOM_STATUS, status);
        db.update(TABLE_ROOMS, cv, COL_ROOM_NAME + " = ?", new String[]{roomName});
    }

    // --- DELETE (Cancel & Remove Booking) ---
    public void deleteBooking(int bookingId, String roomName) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BOOKINGS, COL_BOOKING_ID + " = ?", new String[]{String.valueOf(bookingId)});
        updateRoomStatus(roomName, "Vacant");
    }

    // --- READ (Get Active Booking Details for a Booked Room) ---
    public Booking getApprovedBookingForRoom(String roomName) {
        List<Booking> list = queryBookings(
                COL_B_ROOM_NAME + " = ? AND " + COL_B_STATUS + " = ?",
                new String[]{roomName, "Approved"}
        );
        return list.isEmpty() ? null : list.get(0);
    }

    // --- LOCAL USER MIRROR FOR OFFLINE REGISTER / LOGIN / UPDATE / DELETE ---
    public long upsertLocalUser(String fullName, String email, String contact, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName);
        cv.put("email", email);
        cv.put("contact", contact);
        cv.put("password", password);
        cv.put("role", role);
        return db.insertWithOnConflict("users", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public String[] getLocalUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, full_name, email, contact, password, role FROM users WHERE LOWER(email) = LOWER(?)",
                new String[]{email});
        String[] user = null;
        if (c.moveToFirst()) {
            user = new String[]{
                    String.valueOf(c.getInt(0)),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getString(5)
            };
        }
        c.close();
        return user;
    }

    public void updateLocalUser(String email, String fullName, String contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName);
        cv.put("contact", contact);
        db.update("users", cv, "LOWER(email) = LOWER(?)", new String[]{email});
    }

    public void deleteLocalUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("users", "LOWER(email) = LOWER(?)", new String[]{email});
    }
}