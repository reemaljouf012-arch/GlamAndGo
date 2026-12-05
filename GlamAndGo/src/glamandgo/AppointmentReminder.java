package glamandgo;

import javax.swing.*;
import java.awt.Window;
import java.awt.KeyboardFocusManager;
import java.time.LocalDateTime;
import java.util.*;

/** Session-wide reminders. All timer and UI state is owned by the EDT. */
public final class AppointmentReminder {
    private static TimerHolder state;
    private AppointmentReminder() {}

    public static void start() {
        stop();
        if (!UserAccount.isCustomer() || UserAccount.getCurrentCustomerId() <= 0) return;
        state = new TimerHolder(UserAccount.getCurrentCustomerId());
        state.timer.start();
        state.check();
    }

    public static void stop() {
        if (state != null) {
            state.timer.stop();
            if (state.worker != null) state.worker.cancel(true);
            state = null;
        }
    }

    static LocalDateTime appointmentTime(Map<String,Object> row) {
        return LocalDateTime.parse(row.get("appointment_date").toString() + "T" + row.get("appointment_time").toString());
    }

    static List<Map<String,Object>> upcoming(List<Map<String,Object>> rows) {
        LocalDateTime now = LocalDateTime.now();
        List<Map<String,Object>> result = new ArrayList<>();
        for (Map<String,Object> row : rows) {
            if (!"Upcoming".equals(row.get("status"))) continue;
            LocalDateTime at = appointmentTime(row);
            if (at.isAfter(now) && !at.isAfter(now.plusHours(24))) result.add(row);
        }
        result.sort(Comparator.comparing(AppointmentReminder::appointmentTime));
        return result;
    }

    private static final class TimerHolder {
        final int customerId;
        final javax.swing.Timer timer = new javax.swing.Timer(60000, e -> check());
        final Set<Integer> notified = new HashSet<>();
        SwingWorker<List<Map<String,Object>>,Void> worker;
        boolean showing;
        TimerHolder(int id) { customerId = id; }
        boolean valid() { return state == this && UserAccount.isCustomer() && UserAccount.getCurrentCustomerId() == customerId; }
        void check() {
            if (!valid() || showing || worker != null) return;
            worker = new SwingWorker<>() {
                protected List<Map<String,Object>> doInBackground() throws Exception {
                    return upcoming(DatabaseManager.getAppointments(customerId));
                }
                protected void done() {
                    try {
                        if (!valid() || isCancelled()) return;
                        Window owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
                        if (!(owner instanceof JFrame) || !owner.isShowing() || owner instanceof LogIn) return;
                        for (Map<String,Object> row : get()) {
                            if (!valid()) break;
                            int id = ((Number)row.get("appointment_id")).intValue();
                            if (notified.contains(id)) continue;
                            notified.add(id);
                            showing = true;
                            boolean view = GlamDialog.confirm((JFrame)owner, "Appointment Reminder",
                                "Your beauty appointment is within the next 24 hours!\n\nService: " + row.get("service_name")
                                + "\nSpecialist: " + row.get("employee_name") + "\nDate: " + row.get("appointment_date")
                                + "\nTime: " + row.get("appointment_time"), "View Appointments", "Dismiss");
                            showing = false;
                            if (view && valid() && owner.isShowing()) {
                                new MyAppointments().setVisible(true);
                                owner.dispose();
                            }
                            break;
                        }
                    } catch (Exception ex) { System.err.println("Reminder: " + ex.getMessage()); }
                    finally { showing = false; worker = null; }
                }
            };
            worker.execute();
        }
    }
}
