
package glamandgo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.regex.Pattern;

import static glamandgo.Theme.*;

public class SignUp extends JFrame {

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField confirmPasswordField = new JPasswordField();

    // ===================== Constructor =====================

    public SignUp() {

        setTitle("Glam & Go | Sign Up");
        setSize(520, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();

        mainPanel.setBackground(PINK_50);

        mainPanel.setLayout(
                new BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        );

        mainPanel.setBorder(
                new EmptyBorder(35, 65, 30, 65)
        );

        JLabel brand = label(
                "GLAM & GO",
                heading(36f),
                PINK_950
        );

        JLabel title = label(
                "Create Your Account",
                heading(24f),
                PINK_900
        );

        JLabel subtitle = label(
                "Join us and discover your beauty.",
                text(13f),
                PINK_800
        );

        for (JLabel item : new JLabel[]{
                brand, title, subtitle
        }) {

            item.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );
        }

        // ===================== Registration Form =====================

        JPanel form = new JPanel(
                new GridLayout(9, 1, 0, 8)
        );

        form.setBackground(PINK_100);

        form.setBorder(
                new EmptyBorder(22, 24, 22, 24)
        );

        styleField(nameField);
        styleField(emailField);
        styleField(passwordField);
        styleField(confirmPasswordField);

        PillButton signUpButton = new PillButton(
                "CREATE ACCOUNT",
                15f,
                20,
                10
        ).style(
                PINK_800,
                Color.WHITE,
                null,
                PINK_950
        );

        signUpButton.addActionListener(
                e -> createAccount()
        );

        confirmPasswordField.addActionListener(
                e -> createAccount()
        );

        form.add(formLabel("Full Name"));
        form.add(nameField);

        form.add(formLabel("Email"));
        form.add(emailField);

        form.add(formLabel("Password"));
        form.add(passwordField);

        form.add(formLabel("Confirm Password"));
        form.add(confirmPasswordField);

        form.add(signUpButton);

        // ===================== Login Link =====================

        JLabel loginPrompt = label(
                "Already have an account? Log In",
                text(13f),
                PINK_800
        );

        loginPrompt.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        loginPrompt.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        loginPrompt.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(
                    java.awt.event.MouseEvent e) {

                new LogIn().setVisible(true);

                dispose();
            }

            @Override
            public void mouseEntered(
                    java.awt.event.MouseEvent e) {

                loginPrompt.setForeground(PINK_500);
            }

            @Override
            public void mouseExited(
                    java.awt.event.MouseEvent e) {

                loginPrompt.setForeground(PINK_800);
            }
        });

        // ===================== Footer =====================

        JLabel footer = label(
                "GLAM & GO  |  BEAUTY IN EVERY DETAIL",
                text(10f),
                PINK_800
        );

        footer.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        mainPanel.add(brand);

        mainPanel.add(Box.createVerticalStrut(12));

        mainPanel.add(title);

        mainPanel.add(Box.createVerticalStrut(7));

        mainPanel.add(subtitle);

        mainPanel.add(Box.createVerticalStrut(25));

        mainPanel.add(form);

        mainPanel.add(Box.createVerticalStrut(20));

        mainPanel.add(loginPrompt);

        mainPanel.add(Box.createVerticalGlue());

        mainPanel.add(footer);

        add(mainPanel);
    }

    // ===================== Create Account =====================

    private void createAccount() {

        String name = nameField.getText().trim();

        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        // Validate Empty Fields

        if (name.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            warn("Please fill in all fields.");

            return;
        }

        // Validate Full Name

        if (name.length() < 2) {

            warn("Please enter your full name.");

            return;
        }

        // Validate Email

        if (!EMAIL.matcher(email).matches()) {

            warn("Please enter a valid email address.");

            return;
        }

        // Validate Password Length

        if (password.length() < 6) {

            warn(
                    "Password must contain at least "
                    + "6 characters."
            );

            return;
        }

        // Validate Password Confirmation

        if (!password.equals(confirmPassword)) {

            warn("Passwords do not match.");

            return;
        }

        // Register User

        if (!UserAccount.register(
                name,
                email,
                password)) {

            warn(
                    "An account with this email "
                    + "already exists."
            );

            return;
        }

        // Success Message

        showSuccessDialog();

        // Open Login Page

        new LogIn().setVisible(true);

        dispose();
    }

    // ===================== Warning Message =====================

    private void warn(String message) {

        showStyledDialog(
                "Sign Up",
                "Please Check Your Details",
                "You're almost ready to join Glam & Go.",
                message,
                "Got It",
                false
        );
    }

    // ===================== Success Message =====================

    private void showSuccessDialog() {

        showStyledDialog(
                "Account Created",
                "Welcome to Glam & Go!",
                "Your beauty journey starts here.",
                "Your account has been created successfully!"
                + "<br><br>"
                + "You can now log in and explore our "
                + "services and products.",
                "Log In",
                true
        );
    }

    // ===================== Styled Dialog =====================

    private void showStyledDialog(
            String windowTitle,
            String title,
            String subtitle,
            String message,
            String buttonText,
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

        // ===================== Main Panel =====================

        JPanel root = new JPanel();

        root.setLayout(
                new BoxLayout(root, BoxLayout.Y_AXIS)
        );

        root.setBackground(Color.WHITE);

        root.setBorder(
                new EmptyBorder(35, 35, 35, 35)
        );

        // ===================== Dialog Title =====================

        JLabel titleLabel = htmlLabel(
                title,
                450,
                "center",
                heading(32f),
                PINK_950
        );

        titleLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        titleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        root.add(titleLabel);

        root.add(Box.createVerticalStrut(12));

        // ===================== Dialog Subtitle =====================

        JLabel subtitleLabel = htmlLabel(
                subtitle,
                430,
                "center",
                text(16f),
                PINK_800
        );

        subtitleLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        subtitleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        root.add(subtitleLabel);

        root.add(Box.createVerticalStrut(28));

        // ===================== Message Card =====================

        RoundedPanel messageCard = new RoundedPanel(
                24,
                PINK_50,
                true
        );

        messageCard.setLayout(
                new BoxLayout(
                        messageCard,
                        BoxLayout.Y_AXIS
                )
        );

        int s = RoundedPanel.SH;

        messageCard.setBorder(
                new EmptyBorder(
                        s + 25,
                        s + 25,
                        s + 25,
                        s + 25
                )
        );

        messageCard.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // ===================== Message Icon =====================

        JComponent icon = new DialogIcon(success);

        icon.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        messageCard.add(icon);

        messageCard.add(
                Box.createVerticalStrut(18)
        );

        // ===================== Message Text =====================

        JLabel messageLabel = htmlLabel(
                message,
                380,
                "center",
                text(17f),
                PINK_900
        );

        messageLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        messageLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        messageCard.add(messageLabel);

        root.add(messageCard);

        root.add(Box.createVerticalStrut(28));

        // ===================== Dialog Button =====================

        PillButton doneButton = new PillButton(
                buttonText,
                17f,
                35,
                13
        ).style(
                PINK_800,
                Color.WHITE,
                null,
                PINK_950
        );

        doneButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        doneButton.addActionListener(
                e -> dialog.dispose()
        );

        root.add(doneButton);

        // ===================== Responsive Dialog =====================

        JPanel wrapper = new JPanel(
                new BorderLayout()
        );

        wrapper.setBackground(Color.WHITE);

        wrapper.add(
                root,
                BorderLayout.NORTH
        );

        JScrollPane scroll = new JScrollPane(
                wrapper,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);

        scroll.getViewport().setBackground(
                Color.WHITE
        );

        scroll.getVerticalScrollBar()
                .setUnitIncrement(20);

        dialog.setContentPane(scroll);

        dialog.getRootPane().setDefaultButton(
                doneButton
        );

        Dimension preferred =
                root.getPreferredSize();

        Rectangle screen = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        int width = Math.min(
                Math.max(580, preferred.width + 30),
                screen.width - 40
        );

        int height = Math.min(
                preferred.height + 55,
                screen.height - 60
        );

        dialog.setSize(width, height);

        dialog.setLocationRelativeTo(this);

        dialog.setVisible(true);
    }

    // ===================== Custom Dialog Icon =====================

    private static class DialogIcon extends JComponent {

        private final boolean success;

        DialogIcon(boolean success) {

            this.success = success;

            Dimension size = new Dimension(68, 68);

            setPreferredSize(size);

            setMinimumSize(size);

            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics gr) {

            Graphics2D g = g2(gr);

            int size = 64;

            int x = (getWidth() - size) / 2;

            int y = (getHeight() - size) / 2;

            // Circle Background

            g.setColor(PINK_100);

            g.fillOval(x, y, size, size);

            g.setColor(PINK_700);

            g.setStroke(
                    new BasicStroke(
                            3f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            if (success) {

                // Success Check Mark

                g.drawLine(
                        x + 18,
                        y + 33,
                        x + 28,
                        y + 43
                );

                g.drawLine(
                        x + 28,
                        y + 43,
                        x + 47,
                        y + 23
                );

            } else {

                // Warning Symbol

                g.drawLine(
                        x + 32,
                        y + 17,
                        x + 32,
                        y + 35
                );

                g.fillOval(
                        x + 30,
                        y + 43,
                        4,
                        4
                );
            }

            g.dispose();
        }
    }

    // ===================== Form Label =====================

    private JLabel formLabel(String value) {

        return label(
                value,
                text(14f),
                PINK_950
        );
    }

    // ===================== Field Styling =====================

    private void styleField(JTextField field) {

        field.setFont(text(14f));

        field.setForeground(PINK_950);

        field.setBackground(PINK_50);

        field.setCaretColor(PINK_900);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                PINK_300,
                                1
                        ),
                        new EmptyBorder(
                                8, 10, 8, 10
                        )
                )
        );
    }

    // ===================== Main =====================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new SignUp().setVisible(true)
        );
    }
}
