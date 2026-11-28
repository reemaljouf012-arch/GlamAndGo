package glamandgo;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import static glamandgo.Theme.*;

public final class GlamDialog {

    private GlamDialog() {
    }

    public static void showMessage(Component parent, String title, String message, int messageType) {
        show(parent, title, message, null, "Got it", null, messageType);
    }

    public static boolean confirm(Component parent, String title, String message,
            String confirmText, String cancelText) {
        return show(parent, title, message, null,
                confirmText == null ? "Confirm" : confirmText,
                cancelText == null ? "Cancel" : cancelText, JOptionPane.QUESTION_MESSAGE);
    }

    static boolean show(Component parent, String title, String message, JComponent details,
            String acceptText, String cancelText, int messageType) {
        Window owner = parent instanceof Window ? (Window) parent
                : parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(PINK_50);
        if (message != null && !message.isEmpty()) {
            JTextArea description = new JTextArea(message);
            description.setFont(text(15f));
            description.setForeground(PINK_800);
            description.setOpaque(false);
            description.setEditable(false);
            description.setFocusable(false);
            description.setLineWrap(true);
            description.setWrapStyleWord(true);
            description.setSize(360, Short.MAX_VALUE);
            description.setPreferredSize(new Dimension(360, description.getPreferredSize().height));
            body.add(description, BorderLayout.NORTH);
        }
        if (details != null) {
            body.add(details, BorderLayout.CENTER);
        }

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PINK_50);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        Rectangle bounds = dialog.getGraphicsConfiguration().getBounds();
        Dimension size = body.getPreferredSize();
        scroll.setPreferredSize(new Dimension(Math.min(Math.max(360, size.width) + 20, bounds.width - 80),
                Math.min(size.height, Math.max(120, bounds.height - 220))));

        boolean[] accepted = {false};
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        PillButton accept = new PillButton(acceptText, 14f, 22, 10)
                .style(PINK_800, Color.WHITE, null, PINK_950);
        if (cancelText != null) {
            PillButton cancel = new PillButton(cancelText, 14f, 20, 10)
                    .style(Color.WHITE, PINK_800, PINK_300, PINK_100);
            cancel.addActionListener(e -> dialog.dispose());
            actions.add(cancel);
            dialog.getRootPane().setDefaultButton(cancel);
        } else {
            dialog.getRootPane().setDefaultButton(accept);
        }
        accept.addActionListener(e -> {
            accepted[0] = true;
            dialog.dispose();
        });
        actions.add(accept);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(PINK_50);
        Color accent = messageType == JOptionPane.ERROR_MESSAGE ? new Color(170, 65, 75)
                : messageType == JOptionPane.WARNING_MESSAGE ? new Color(176, 119, 55) : PINK_800;
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, accent), new EmptyBorder(24, 26, 22, 26)));
        content.add(label(title, heading(23f), PINK_900), BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return accepted[0];
    }
}
