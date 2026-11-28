
package glamandgo;

import java.sql.SQLException;
import java.util.Map;
import java.util.Locale;

public class UserAccount {

    // ===================== Current Session =====================

    private static int currentUserId;
    private static int currentCustomerId;

    private static String currentUserName;
    private static String currentUserEmail;
    private static String currentUserRole;

    // ===================== Register =====================

    public static boolean register(
            String name,
            String email,
            String password) {

        if (name == null || email == null || password == null) {
            return false;
        }

        String cleanName = name.trim();
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);

        if (cleanName.isEmpty()
                || cleanEmail.isEmpty()
                || password.isEmpty()) {

            return false;
        }

        try {

            if (DatabaseManager.emailExists(cleanEmail)) {
                return false;
            }

            return DatabaseManager.register(
                    cleanName,
                    cleanEmail,
                    password
            );

        } catch (SQLException e) {

            System.err.println(
                    "Registration error: " + e.getMessage());

            return false;
        }
    }

    // ===================== Login =====================

    public static boolean login(
            String email,
            String password) {

        logout();

        if (email == null || password == null) {
            return false;
        }

        try {

            Map<String, Object> user =
                    DatabaseManager.login(
                            email.trim().toLowerCase(Locale.ROOT),
                            password
                    );

            if (user == null) {
                return false;
            }

            currentUserId =
                    ((Number) user.get("user_id")).intValue();

            Object customerId = user.get("customer_id");

            currentCustomerId = customerId == null
                    ? 0
                    : ((Number) customerId).intValue();

            currentUserName =
                    (String) user.get("full_name");

            currentUserEmail =
                    (String) user.get("email");

            currentUserRole =
                    (String) user.get("role");

            return true;

        } catch (SQLException e) {

            logout();

            System.err.println(
                    "Login error: " + e.getMessage());

            return false;
        }
    }

    // ===================== Set Current User =====================

    public static void setCurrentUser(String email) {

        if (email == null
                || currentUserId == 0
                || !email.trim().equalsIgnoreCase(currentUserEmail)) {

            return;
        }

        refreshCurrentUser();
    }

    // ===================== Refresh Current User =====================

    public static boolean refreshCurrentUser() {

        if (!isLoggedIn()) {
            return false;
        }

        try {

            Map<String, Object> user =
                    DatabaseManager.getUser(currentUserId);

            if (user == null) {

                logout();
                return false;
            }

            currentUserName =
                    (String) user.get("full_name");

            currentUserEmail =
                    (String) user.get("email");

            currentUserRole =
                    (String) user.get("role");

            Object customerId = user.get("customer_id");

            currentCustomerId = customerId == null
                    ? 0
                    : ((Number) customerId).intValue();

            return true;

        } catch (SQLException e) {

            System.err.println(
                    "Refresh account error: " + e.getMessage());

            return false;
        }
    }

    // ===================== Update Current User =====================

    public static boolean updateCurrentUser(
            String newName,
            String newEmail) {

        if (!isLoggedIn()
                || newName == null
                || newEmail == null) {

            return false;
        }

        String cleanName = newName.trim();
        String cleanEmail = newEmail.trim().toLowerCase(Locale.ROOT);

        if (cleanName.isEmpty() || cleanEmail.isEmpty()) {
            return false;
        }

        try {

            if (!cleanEmail.equalsIgnoreCase(currentUserEmail)
                    && DatabaseManager.emailExists(cleanEmail)) {

                return false;
            }

            boolean updated =
                    DatabaseManager.updateUser(
                            currentUserId,
                            cleanName,
                            cleanEmail
                    );

            if (updated) {

                currentUserName = cleanName;
                currentUserEmail = cleanEmail;
            }

            return updated;

        } catch (SQLException e) {

            System.err.println(
                    "Update account error: " + e.getMessage());

            return false;
        }
    }

    // ===================== Update Customer Details =====================

    public static boolean updateCustomerDetails(
            String phone,
            String address) {

        if (!isLoggedIn() || currentCustomerId <= 0) {
            return false;
        }

        try {

            return DatabaseManager.updateCustomer(
                    currentCustomerId,
                    phone,
                    address
            );

        } catch (SQLException e) {

            System.err.println(
                    "Customer update error: " + e.getMessage());

            return false;
        }
    }

    // ===================== Get Customer Details =====================

    public static Map<String, Object> getCurrentUserDetails() {

        if (!isLoggedIn()) {
            return null;
        }

        try {

            return DatabaseManager.getUser(currentUserId);

        } catch (SQLException e) {

            System.err.println(
                    "Account details error: " + e.getMessage());

            return null;
        }
    }

    // ===================== Change Password =====================

    public static boolean changePassword(
            String oldPassword,
            String newPassword) {

        if (!isLoggedIn()
                || oldPassword == null
                || newPassword == null
                || newPassword.isEmpty()) {

            return false;
        }

        try {

            return DatabaseManager.changePassword(
                    currentUserId,
                    oldPassword,
                    newPassword
            );

        } catch (SQLException e) {

            System.err.println(
                    "Password update error: " + e.getMessage());

            return false;
        }
    }

    // ===================== Get Current User =====================

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static int getCurrentCustomerId() {
        return currentCustomerId;
    }

    public static String getCurrentUserName() {
        return currentUserName;
    }

    public static String getCurrentUserEmail() {
        return currentUserEmail;
    }

    public static String getCurrentUserRole() {
        return currentUserRole;
    }

    // ===================== User Role =====================

    public static boolean isAdmin() {

        return "ADMIN".equals(currentUserRole);
    }

    public static boolean isCustomer() {

        return "CUSTOMER".equals(currentUserRole);
    }

    public static boolean isLoggedIn() {

        return currentUserId > 0;
    }

    // ===================== Logout =====================

    public static void logout() {

        currentUserId = 0;
        currentCustomerId = 0;

        currentUserName = null;
        currentUserEmail = null;
        currentUserRole = null;
    }
}
