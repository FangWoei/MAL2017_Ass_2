package com.foo.mal2017_ass_2.repository;

import android.content.Context;

import com.foo.mal2017_ass_2.database.DatabaseHelper;
import com.foo.mal2017_ass_2.model.Booking;
import com.foo.mal2017_ass_2.model.Room;

import java.util.List;

public class RoomlyRepository {

    public interface DataCallback<T> {
        void onComplete(T data, String syncNote);
    }

    private final DatabaseHelper localDb;

    public RoomlyRepository(Context context) {
        this.localDb = DatabaseHelper.getInstance(context);
    }

    // READ: Fetch all 7 rooms from local SQLite
    public void fetchAllRooms(DataCallback<List<Room>> callback) {
        callback.onComplete(localDb.getAllRooms(), "Loaded from local SQLite");
    }

    // CREATE: Save booking in SQLite with overlap validation
    public void createBooking(String roomName, String userEmail, String userName,
                              String date, String startTime, String endTime,
                              String requestType, String status, String notes,
                              DataCallback<Long> callback) {
        long rowId = localDb.addBooking(roomName, userEmail, userName, date, startTime, endTime, requestType, status, notes);
        if (rowId == -1) {
            callback.onComplete(-1L, "Overlapping booking blocked");
        } else {
            callback.onComplete(rowId, "Saved in local SQLite");
        }
    }

    // UPDATE: Update booking status in SQLite
    public void updateBookingStatus(int bookingId, String roomName, String newStatus, DataCallback<Boolean> callback) {
        localDb.updateBookingStatus(bookingId, roomName, newStatus);
        callback.onComplete(true, "Updated in local SQLite");
    }

    // DELETE: Remove booking from SQLite and release room
    public void deleteBooking(int bookingId, String roomName, DataCallback<Boolean> callback) {
        localDb.deleteBooking(bookingId, roomName);
        callback.onComplete(true, "Deleted from local SQLite");
    }

    public List<Booking> getPendingRequests() {
        return localDb.getPendingRequests();
    }

    public List<Booking> getBookingsByUser(String email) {
        return localDb.getBookingsByUser(email);
    }

    public List<Room> getAvailableRooms(String date, String start, String end) {
        return localDb.getAvailableRooms(date, start, end);
    }
}