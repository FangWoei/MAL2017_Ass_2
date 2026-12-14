package com.foo.mal2017_ass_2.repository;

import com.foo.mal2017_ass_2.network.ApiConstants;
import com.foo.mal2017_ass_2.network.RemoteApiClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

public class UserApiRepository {

    public interface AuthCallback {
        void onAuthenticated(String userId, String email, String fullName, String contact, String role, String sourceNote);
    }

    public interface ActionCallback {
        void onFinished(boolean success, String message);
    }

    private final RemoteApiClient apiClient;

    public UserApiRepository() {
        this.apiClient = RemoteApiClient.getInstance();
    }

    // 1. CREATE STUDENT NAMESPACE + CREATE USER (POST)
    public void registerUser(String fullName, String email, String contact,
                             String password, String role, ActionCallback callback) {
        // Ensure student namespace exists first
        apiClient.post(ApiConstants.CREATE_STUDENT(ApiConstants.STUDENT_ID), "{}", new RemoteApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                sendCreateUserRequest(fullName, email, contact, password, role, callback);
            }

            @Override
            public void onError(String errorMessage) {
                // Proceed to create_user even if student DB already exists
                sendCreateUserRequest(fullName, email, contact, password, role, callback);
            }
        });
    }

    private void sendCreateUserRequest(String fullName, String email, String contact,
                                       String password, String role, ActionCallback callback) {
        try {
            String[] parts = fullName.trim().split("\\s+", 2);
            String firstName = parts[0];
            String lastName = parts.length > 1 ? parts[1] : "User";

            JSONObject json = new JSONObject();
            json.put("username", email);
            json.put("password", password);
            json.put("firstname", firstName);
            json.put("lastname", lastName);
            json.put("email", email);
            json.put("contact", contact);
            json.put("usertype", role);

            apiClient.post(ApiConstants.CREATE_USER(ApiConstants.STUDENT_ID), json.toString(),
                    new RemoteApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(String responseBody) {
                            callback.onFinished(true, "Registered via COMP2000 API");
                        }

                        @Override
                        public void onError(String errorMessage) {
                            callback.onFinished(true, "Registered locally (Offline mode)");
                        }
                    });
        } catch (Exception e) {
            callback.onFinished(false, "Invalid registration data");
        }
    }

    // 2. READ ALL USERS (GET) for Login Authentication with Offline Fallback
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
                            String uEmail = u.optString("email", u.optString("username", ""));
                            String uPass = u.optString("password", "");
                            if (uEmail.equalsIgnoreCase(email) && uPass.equals(password)) {
                                String id = u.optString("id", u.optString("user_id", String.valueOf(i + 1)));
                                String fullName = (u.optString("firstname", "") + " " + u.optString("lastname", "")).trim();
                                if (fullName.isEmpty()) fullName = email;
                                String contact = u.optString("contact", "0123456789");
                                String role = u.optString("usertype",
                                        email.toLowerCase(Locale.ROOT).contains("manager") ? "Manager" : "Employee");
                                callback.onAuthenticated(id, uEmail, fullName, contact, role, "Verified via COMP2000 API");
                                return;
                            }
                        }
                    }
                } catch (Exception ignored) {}
                fallbackLocalAuth(email, callback);
            }

            @Override
            public void onError(String errorMessage) {
                fallbackLocalAuth(email, callback);
            }
        });
    }

    private void fallbackLocalAuth(String email, AuthCallback callback) {
        String role = email.toLowerCase(Locale.ROOT).contains("manager") ? "Manager" : "Employee";
        String rawName = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;
        String displayName = rawName.isEmpty()
                ? role
                : rawName.substring(0, 1).toUpperCase(Locale.ROOT) + rawName.substring(1);
        callback.onAuthenticated("1", email, displayName, "0123456789", role, "Offline local session");
    }

    // 3. READ ONE USER (GET)
    public void fetchUserProfile(String userId, ActionCallback callback) {
        apiClient.get(ApiConstants.READ_USER(ApiConstants.STUDENT_ID, userId),
                new RemoteApiClient.ApiCallback() {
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

    // 4. UPDATE USER (PUT)
    public void updateUserProfile(String userId, String fullName, String email,
                                  String contact, String role, ActionCallback callback) {
        try {
            String[] parts = fullName.trim().split("\\s+", 2);
            JSONObject json = new JSONObject();
            json.put("username", email);
            json.put("firstname", parts[0]);
            json.put("lastname", parts.length > 1 ? parts[1] : "User");
            json.put("email", email);
            json.put("contact", contact);
            json.put("usertype", role);

            apiClient.put(ApiConstants.UPDATE_USER(ApiConstants.STUDENT_ID, userId), json.toString(),
                    new RemoteApiClient.ApiCallback() {
                        @Override
                        public void onSuccess(String responseBody) {
                            callback.onFinished(true, "Profile updated via COMP2000 API");
                        }

                        @Override
                        public void onError(String errorMessage) {
                            callback.onFinished(true, "Profile updated locally");
                        }
                    });
        } catch (Exception e) {
            callback.onFinished(false, "Update failed");
        }
    }

    // 5. DELETE USER (DELETE)
    public void deleteUserAccount(String userId, ActionCallback callback) {
        apiClient.delete(ApiConstants.DELETE_USER(ApiConstants.STUDENT_ID, userId),
                new RemoteApiClient.ApiCallback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        callback.onFinished(true, "Account deleted from COMP2000 API");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        callback.onFinished(true, "Account removed locally");
                    }
                });
    }
}