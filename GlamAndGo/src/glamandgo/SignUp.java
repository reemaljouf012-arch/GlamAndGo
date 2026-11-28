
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
                "Welcome to Glam & Go!",
                "Your beauty journey starts here.",
                "Your account has been created successfully!"
                + "\n\n"
                + "You can now log in and explore our "
                + "services and products.",
                "Log In",
                true
        );
    }

    // ===================== Styled Dialog =====================

    private void showStyledDialog(
            String title,
            String subtitle,
            String message,
            String buttonText,
            boolean success) {
        GlamDialog.show(this, title, subtitle + "\n\n" + message, null, buttonText, null,
                success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    // ===================== Custom Dialog Icon =====================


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
