package glamandgo;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import static glamandgo.Theme.*;

public final class GlamDialog {

    private static final Color BACKGROUND = Color.WHITE;
    private static final Color BORDER = new Color(232, 207, 215);
    private static final Color TITLE = new Color(112, 65, 79);
    private static final Color BODY = new Color(105, 91, 96);
    private static final Color PRIMARY = new Color(151, 83, 105);

    private GlamDialog() {
    }

    // ===================== Information / Success / Warning =====================

    public static void showMessage(
            Component parent,
            String title,
            String message,
            int messageType) {

        Window owner = parent == null
                ? null
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
                owner,
                title,
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel content = createContent(title, message);

        String buttonText = "Got it";
        PillButton close = new PillButton(
                buttonText, 12f, 17, 8
        ).style(PRIMARY, Color.WHITE, null, TITLE);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );
        actions.setOpaque(false);
        actions.add(close);
        content.add(actions, BorderLayout.SOUTH);

        close.addActionListener(e -> dialog.dispose());

        dialog.setContentPane(createWrapper(content));
        dialog.getRootPane().setDefaultButton(close);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(310, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // ===================== Confirmation =====================

    public static boolean confirm(
            Component parent,
            String title,
            String message,
            String confirmText,
            String cancelText) {

        Window owner = parent == null
                ? null
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
                owner,
                title,
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        boolean[] confirmed = {false};
        JPanel content = createContent(title, message);

        PillButton cancel = new PillButton(
                cancelText == null ? "Cancel" : cancelText,
                12f, 16, 8
        ).style(Color.WHITE, PRIMARY, BORDER, new Color(250, 245, 247));

        PillButton accept = new PillButton(
                confirmText == null ? "Confirm" : confirmText,
                12f, 18, 8
        ).style(PRIMARY, Color.WHITE, null, TITLE);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(accept);
        content.add(actions, BorderLayout.SOUTH);

        cancel.addActionListener(e -> dialog.dispose());
        accept.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        dialog.setContentPane(createWrapper(content));
        dialog.getRootPane().setDefaultButton(accept);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(340, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return confirmed[0];
    }

    // ===================== Shared Design =====================

    private static JPanel createContent(String title, String message) {

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(17, 19, 15, 19));

        JLabel headingLabel = label(
                title == null ? "" : title,
                heading(17f),
                TITLE
        );

        JTextArea description = new JTextArea(
                message == null ? "" : message
        );
        description.setFont(text(13f));
        description.setForeground(BODY);
        description.setBackground(BACKGROUND);
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(null);
        description.setOpaque(false);
        description.setColumns(27);
        description.setRows(calculateRows(message));

        content.add(headingLabel, BorderLayout.NORTH);
        content.add(description, BorderLayout.CENTER);

        return content;
    }

    private static int calculateRows(String message) {
        if (message == null || message.trim().isEmpty()) {
            return 1;
        }

        int lines = message.split("\\n", -1).length;
        return Math.max(1, Math.min(5, lines));
    }

    private static JPanel createWrapper(JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACKGROUND);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(1, 1, 1, 1)
        ));
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }
}
