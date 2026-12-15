package com.foo.mal2017_ass_2.repository;

import android.content.Context;

import com.foo.mal2017_ass_2.network.ApiConstants;
import com.foo.mal2017_ass_2.network.RemoteApiClient;

import org.json.JSONArray;
import org.json.JSONObject;

public class UserApiRepository {

    public interface AuthCallback {
        void onResult(boolean success, String userId, String email, String fullName,
                      String contact, String role, String message);
    }

    public interface ActionCallback {
        void onFinished(boolean success, String message);
    }

    private final RemoteApiClient apiClient;

    public UserApiRepository() {
        this.apiClient = RemoteApiClient.getInstance();
    }

    public UserApiRepository(Context context) {
        this.apiClient = RemoteApiClient.getInstance();
    }

    // 1. CREATE (POST create_student + create_user on worker thread)
    public void registerUser(String fullName, String email, String contact,
                             String password, String role, ActionCallback callback) {
        apiClient.post(ApiConstants.CREATE_STUDENT(ApiConstants.STUDENT_ID), "{}", new RemoteApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                sendCreateUser(fullName, email, contact, password, role, callback);
            }

            @Override
            public void onError(String errorMessage) {
                sendCreateUser(fullName, email, contact, password, role, callback);
            }
        });
    }

    private void sendCreateUser(String fullName, String email, String contact,
                                String password, String role, ActionCallback callback) {
        try {
            String[] parts = fullName.trim().split("\\s+", 2);
            JSONObject json = new JSONObject();
            json.put("username", email);
            json.put("password", password);
            json.put("firstname", parts[0]);
            json.put("lastname", parts.length > 1 ? parts[1] : "User");
            json.put("email", email);
            json.put("contact", contact);
            json.put("usertype", role);

            apiClient.post(ApiConstants.CREATE_USER(ApiConstants.STUDENT_ID), json.toString(),
                    new RemoteApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(String responseBody) {
                            callback.onFinished(true, "Account created via COMP2000 API");
                        }

                        @Override
                        public void onError(String errorMessage) {
                            callback.onFinished(false, "Registration failed: " + errorMessage);
                        }
                    });
        } catch (Exception e) {
            callback.onFinished(false, "Invalid registration data");
        }
    }

    // 2. READ ALL USERS (GET read_all_users on worker thread — strict check, no offline bypass)
    public void authenticateUser(String email, String password, AuthCallback callback) {
        apiClient.get(ApiConstants.READ_ALL_USERS(ApiConstants.STUDENT_ID), new RemoteApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    JSONArray users = responseBody.trim().startsWith("[")
                            ? new JSONArray(responseBody)
                            : new JSONObject(responseBody).optJSONArray("users");

                    if (users != null) {
                        for (int i = 0; i < users.length(); i++) {
                            JSONObject u = users.getJSONObject(i);
                            String uName = u.optString("username", "");
                            String uEmail = u.optString("email", uName);
                            String uPass = u.optString("password", "");

                            if (uEmail.equalsIgnoreCase(email) || uName.equalsIgnoreCase(email)) {
                                if (!uPass.equals(password)) {
                                    callback.onResult(false, "", "", "", "", "", "Incorrect password");
                                    return;
                                }
                                String name = (u.optString("firstname", "") + " " + u.optString("lastname", "")).trim();
                                String contact = u.optString("contact", "0123456789");
                                String role = u.optString("usertype", "Employee");
                                callback.onResult(true, uName, uEmail, name.isEmpty() ? uEmail : name, contact, role,
                                        "Verified via COMP2000 API");
                                return;
                            }
                        }
                    }
                    callback.onResult(false, "", "", "", "", "", "Account not registered. Please create an account first.");
                } catch (Exception e) {
                    callback.onResult(false, "", "", "", "", "", "Failed to parse server response");
                }
            }

            @Override
            public void onError(String errorMessage) {
                callback.onResult(false, "", "", "", "", "", "Server unreachable (check UoP VPN): " + errorMessage);
            }
        });
    }

    // 3. READ ONE USER (GET read_user/{student_id}/{username})
    public void fetchUserProfile(String username, ActionCallback callback) {
        apiClient.get(ApiConstants.READ_USER(ApiConstants.STUDENT_ID, username), new RemoteApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                callback.onFinished(true, responseBody);
            }

            @Override
            public void onError(String errorMessage) {
                callback.onFinished(false, errorMessage);
            }
        });
    }

    // 4. UPDATE USER (PUT update_user/{student_id}/{username})
    public void updateUserProfile(String username, String password, String fullName, String email,
                                  String contact, String role, ActionCallback callback) {
        try {
            String[] parts = fullName.trim().split("\\s+", 2);
            JSONObject json = new JSONObject();
            json.put("username", username);
            json.put("password", password);
            json.put("firstname", parts[0]);
            json.put("lastname", parts.length > 1 ? parts[1] : "User");
            json.put("email", email);
            json.put("contact", contact);
            json.put("usertype", role);

            apiClient.put(ApiConstants.UPDATE_USER(ApiConstants.STUDENT_ID, username), json.toString(),
                    new RemoteApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(String responseBody) {
                            callback.onFinished(true, "Profile updated via COMP2000 API");
                        }

                        @Override
                        public void onError(String errorMessage) {
                            callback.onFinished(false, "Update failed: " + errorMessage);
                        }
                    });
        } catch (Exception e) {
            callback.onFinished(false, "Update failed");
        }
    }

    // 5. DELETE USER (DELETE delete_user/{student_id}/{username})
    public void deleteUserAccount(String username, ActionCallback callback) {
        apiClient.delete(ApiConstants.DELETE_USER(ApiConstants.STUDENT_ID, username), new RemoteApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                callback.onFinished(true, "Account deleted from COMP2000 API");
            }

            @Override
            public void onError(String errorMessage) {
                callback.onFinished(false, "Delete failed: " + errorMessage);
            }
        });
    }
}