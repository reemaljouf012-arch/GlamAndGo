
package glamandgo;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import static glamandgo.Theme.*;

public class MyAppointments extends JFrame {

    // ===================== Appointment Class =====================

    static class Appointment {

        final String serviceName;
        final String employeeName;
        final String date;
        final String time;

        String status;

        Appointment(String serviceName, String employeeName,
                String date, String time) {

            this.serviceName = serviceName;
            this.employeeName = employeeName;
            this.date = date;
            this.time = time;
            this.status = "Upcoming";
        }
    }

    // ===================== Shared Appointment Storage =====================

    static final ArrayList<Appointment> appointments =
            new ArrayList<>();

    public static void addAppointment(
            String serviceName,
            String employeeName,
            String date,
            String time) {

        appointments.add(new Appointment(
                serviceName,
                employeeName,
                date,
                time
        ));
    }

    private final JPanel appointmentsPanel = vbox();

    // ===================== Constructor =====================

    public MyAppointments() {

        setTitle("Glam & Go | My Appointments");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1100, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(navbar(this::navigate), BorderLayout.NORTH);

        PageBody body = new PageBody();

        body.add(buildTitle());
        body.add(buildAppointments());
        body.add(footer(this::navigate));

        JScrollPane scroll = new JScrollPane(
                body,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);

        scroll.getVerticalScrollBar().setUnitIncrement(24);

        add(scroll, BorderLayout.CENTER);

        refreshAppointments();
    }

    // ===================== Page Title =====================

    private JComponent buildTitle() {

        JPanel content = vbox();

        content.add(sectionTitle(
                "My Appointments",
                "Keep track of your beauty appointments.",
                PINK_900,
                PINK_800
        ));

        return new Section(
                PINK_50,
                55,
                1200,
                content
        );
    }

    // ===================== Appointments Section =====================

    private JComponent buildAppointments() {

        JPanel content = vbox();

        content.add(appointmentsPanel);

        return new Section(
                Color.WHITE,
                40,
                1000,
                content
        );
    }

    // ===================== Refresh Appointments =====================

    private void refreshAppointments() {

        appointmentsPanel.removeAll();

        if (appointments.isEmpty()) {

            appointmentsPanel.add(buildEmptyState());

        } else {

            for (int i = 0; i < appointments.size(); i++) {

                Appointment appointment = appointments.get(i);

                appointmentsPanel.add(
                        buildAppointmentCard(appointment)
                );

                if (i < appointments.size() - 1) {

                    appointmentsPanel.add(
                            Box.createVerticalStrut(22)
                    );
                }
            }
        }

        appointmentsPanel.revalidate();
        appointmentsPanel.repaint();
    }

    // ===================== Empty State =====================

    private JComponent buildEmptyState() {

        RoundedPanel card = new RoundedPanel(
                28,
                PINK_50,
                true
        );

        card.setLayout(new BoxLayout(
                card,
                BoxLayout.Y_AXIS
        ));

        card.setBorder(new EmptyBorder(
                55, 30, 55, 30
        ));

        JLabel title = label(
                "No Appointments Yet",
                heading(30f),
                PINK_900
        );

        JLabel message = htmlLabel(
                "You haven't booked any appointments yet. "
                + "Explore our services and book your next beauty session.",
                480,
                "center",
                text(17f),
                PINK_800
        );

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        PillButton bookButton = new PillButton(
                "Explore Services",
                16f,
                28,
                11
        ).style(
                PINK_800,
                Color.WHITE,
                null,
                PINK_950
        );

        bookButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        bookButton.addActionListener(e -> {
            new Services().setVisible(true);
            dispose();
        });

        card.add(title);
        card.add(Box.createVerticalStrut(14));
        card.add(message);
        card.add(Box.createVerticalStrut(25));
        card.add(bookButton);

        return card;
    }

    // ===================== Appointment Card =====================

    private JComponent buildAppointmentCard(
            Appointment appointment) {

        RoundedPanel card = new RoundedPanel(
                26,
                PINK_50,
                true
        );

        card.setLayout(new BorderLayout(25, 0));

        int s = RoundedPanel.SH;

        card.setBorder(new EmptyBorder(
                s + 24,
                s + 28,
                s + 24,
                s + 28
        ));

        // Appointment Information

        JPanel info = vbox();

        JLabel service = label(
                appointment.serviceName,
                heading(25f),
                PINK_900
        );

        JLabel employee = label(
                "Specialist: " + appointment.employeeName,
                text(16f),
                PINK_800
        );

        JLabel date = label(
                "Date: " + appointment.date,
                text(16f),
                PINK_800
        );

        JLabel time = label(
                "Time: " + appointment.time,
                text(16f),
                PINK_800
        );

        for (JComponent component : new JComponent[]{
                service, employee, date, time
        }) {

            component.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        info.add(service);
        info.add(Box.createVerticalStrut(12));
        info.add(employee);
        info.add(Box.createVerticalStrut(8));
        info.add(date);
        info.add(Box.createVerticalStrut(8));
        info.add(time);

        card.add(info, BorderLayout.CENTER);

        // Status and Actions

        JPanel actions = vbox();

        JLabel status = label(
                appointment.status,
                heading(17f),
                appointment.status.equals("Upcoming")
                        ? PINK_800 : PINK_500
        );

        status.setAlignmentX(Component.CENTER_ALIGNMENT);

        actions.add(status);
        actions.add(Box.createVerticalStrut(22));

        if (appointment.status.equals("Upcoming")) {

            PillButton cancelButton = new PillButton(
                    "Cancel Booking",
                    14f,
                    20,
                    9
            ).style(
                    Color.WHITE,
                    PINK_800,
                    PINK_300,
                    PINK_100
            );

            cancelButton.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            cancelButton.addActionListener(e ->
                    cancelAppointment(appointment)
            );

            actions.add(cancelButton);
        }

        card.add(actions, BorderLayout.EAST);

        return card;
    }

    // ===================== Cancel Appointment =====================

    private void cancelAppointment(Appointment appointment) {

        if (!appointment.status.equals("Upcoming")) {
            return;
        }

        boolean confirmed = showAppointmentDialog(
                "Cancel Appointment",
                "Are You Sure?",
                "Please review your appointment before cancelling.",
                appointment,
                false
        );

        if (!confirmed) {
            return;
        }

        appointment.status = "Cancelled";

        refreshAppointments();

        showAppointmentDialog(
                "Appointment Cancelled",
                "Booking Cancelled!",
                "Your appointment has been cancelled successfully.",
                appointment,
                true
        );
    }

    // ===================== Styled Appointment Dialog =====================

    private boolean showAppointmentDialog(
            String windowTitle,
            String title,
            String subtitle,
            Appointment appointment,
            boolean success) {

        JDialog dialog = new JDialog(
                this,
                windowTitle,
                true
        );

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setResizable(false);

        final boolean[] confirmed = {false};

        JPanel root = new JPanel(new BorderLayout(0, 28));

        root.setBackground(Color.WHITE);

        root.setBorder(new EmptyBorder(
                38, 35, 35, 35
        ));

        // ===================== Dialog Header =====================

        JPanel header = vbox();

        JLabel titleLabel = label(
                title,
                heading(38f),
                PINK_950
        );

        titleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        JLabel subtitleLabel = htmlLabel(
                subtitle,
                450,
                "center",
                text(17f),
                PINK_800
        );

        subtitleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        header.add(titleLabel);

        header.add(Box.createVerticalStrut(15));

        header.add(subtitleLabel);

        root.add(header, BorderLayout.NORTH);

        // ===================== Appointment Details =====================

        RoundedPanel details = new RoundedPanel(
                24,
                PINK_50,
                true
        );

        details.setLayout(new BoxLayout(
                details,
                BoxLayout.Y_AXIS
        ));

        int s = RoundedPanel.SH;

        details.setBorder(new EmptyBorder(
                s + 25,
                s + 24,
                s + 25,
                s + 24
        ));

        details.add(dialogRow(
                "SERVICE",
                appointment.serviceName
        ));

        details.add(Box.createVerticalStrut(22));

        details.add(dialogRow(
                "SPECIALIST",
                appointment.employeeName
        ));

        details.add(Box.createVerticalStrut(22));

        details.add(dialogRow(
                "DATE",
                appointment.date
        ));

        details.add(Box.createVerticalStrut(22));

        details.add(dialogRow(
                "TIME",
                appointment.time
        ));

        if (success) {

            details.add(Box.createVerticalStrut(22));

            JSeparator separator = new JSeparator();

            separator.setForeground(PINK_300);

            separator.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 1)
            );

            details.add(separator);

            details.add(Box.createVerticalStrut(20));

            details.add(dialogRow(
                    "STATUS",
                    appointment.status
            ));
        }

        root.add(details, BorderLayout.CENTER);

        // ===================== Dialog Buttons =====================

        JPanel buttons = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER,
                        15,
                        0
                )
        );

        buttons.setOpaque(false);

        if (!success) {

            PillButton backButton = new PillButton(
                    "Go Back",
                    17f,
                    28,
                    13
            ).style(
                    PINK_100,
                    PINK_900,
                    PINK_300,
                    PINK_200
            );

            backButton.addActionListener(e ->
                    dialog.dispose()
            );

            buttons.add(backButton);
        }

        PillButton confirmButton = new PillButton(
                success ? "Done" : "Cancel Booking",
                17f,
                28,
                13
        ).style(
                PINK_800,
                Color.WHITE,
                null,
                PINK_950
        );

        confirmButton.addActionListener(e -> {

            confirmed[0] = true;

            dialog.dispose();
        });

        buttons.add(confirmButton);

        root.add(buttons, BorderLayout.SOUTH);

        // ===================== Responsive Dialog =====================

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.setBackground(Color.WHITE);

        wrapper.add(root, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(
                wrapper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);

        scroll.getViewport().setBackground(Color.WHITE);

        scroll.getVerticalScrollBar().setUnitIncrement(20);

        dialog.setContentPane(scroll);

        Dimension preferred = root.getPreferredSize();

        Rectangle screen = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        int width = Math.min(
                Math.max(650, preferred.width + 35),
                screen.width - 40
        );

        int height = Math.min(
                preferred.height + 65,
                screen.height - 60
        );

        dialog.setSize(width, height);

        dialog.setLocationRelativeTo(this);

        dialog.setVisible(true);

        return confirmed[0];
    }

    // ===================== Dialog Details Row =====================

    private JComponent dialogRow(
            String title,
            String value) {

        JPanel row = new JPanel(
                new BorderLayout(20, 0)
        );

        row.setOpaque(false);

        JLabel titleLabel = label(
                title,
                text(15f),
                PINK_700
        );

        String safeValue = value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        JLabel valueLabel = htmlLabel(
                safeValue,
                225,
                "right",
                text(17f),
                PINK_950
        );

        valueLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        row.add(titleLabel, BorderLayout.WEST);

        row.add(valueLabel, BorderLayout.CENTER);

        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        return fixedHeight(row);
    }

    // ===================== Navigation =====================

    private void navigate(String page) {

        switch (page) {

            case "Home":

                new Home().setVisible(true);

                dispose();

                break;

            case "Services":

                new Services().setVisible(true);

                dispose();

                break;

            case "Products":

                new Products().setVisible(true);

                dispose();

                break;

            case "Cart":
            case "Shopping Cart":

                new ShoppingCart().setVisible(true);

                dispose();

                break;

            case "My Account":

                new MyAccount().setVisible(true);

                dispose();

                break;

            case "Appointments":
            case "My Appointments":

                break;

            default:

                JOptionPane.showMessageDialog(
                        this,
                        "\"" + page + "\" page is not connected yet.",
                        "Glam & Go",
                        JOptionPane.INFORMATION_MESSAGE
                );
        }
    }

    // ===================== Main =====================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new MyAppointments().setVisible(true)
        );
    }
}
