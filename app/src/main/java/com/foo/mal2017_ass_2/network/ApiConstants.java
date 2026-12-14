package com.foo.mal2017_ass_2.network;

public final class ApiConstants {

    public static final String STUDENT_ID = "10965722";

    // Updated COMP2000 Coursework API base URL
    public static final String COURSEWORK_BASE_URL =
            "http://10.240.72.28/comp2000/coursework/";

    public static String CREATE_STUDENT(String studentId) {
        return COURSEWORK_BASE_URL + "create_student/" + studentId;
    }

    public static String CREATE_USER(String studentId) {
        return COURSEWORK_BASE_URL + "create_user/" + studentId;
    }

    public static String READ_ALL_USERS(String studentId) {
        return COURSEWORK_BASE_URL + "read_all_users/" + studentId;
    }

    public static String READ_USER(String studentId, String userId) {
        return COURSEWORK_BASE_URL + "read_user/" + studentId + "/" + userId;
    }

    public static String UPDATE_USER(String studentId, String userId) {
        return COURSEWORK_BASE_URL + "update_user/" + studentId + "/" + userId;
    }

    public static String DELETE_USER(String studentId, String userId) {
        return COURSEWORK_BASE_URL + "delete_user/" + studentId + "/" + userId;
    }

    public static final int CONNECT_TIMEOUT_MS = 4000;
    public static final int READ_TIMEOUT_MS = 4000;

    private ApiConstants() {}
}