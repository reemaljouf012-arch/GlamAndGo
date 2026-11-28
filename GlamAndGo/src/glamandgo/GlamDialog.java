package glamandgo;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import static glamandgo.Theme.*;

public final class GlamDialog {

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

        JPanel card = createCard(title, message);

        Color accent = messageType == JOptionPane.ERROR_MESSAGE
                ? new Color(170, 65, 75)
                : messageType == JOptionPane.WARNING_MESSAGE
                ? new Color(176, 119, 55)
                : PINK_800;

        JLabel line = new JLabel();
        line.setOpaque(true);
        line.setBackground(accent);
        line.setPreferredSize(new Dimension(5, 1));

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(PINK_50);
        content.setBorder(new EmptyBorder(25, 28, 24, 28));

        content.add(card, BorderLayout.CENTER);

        PillButton close = new PillButton(
                "Got it", 14f, 25, 10
        ).style(PINK_800, Color.WHITE, null, PINK_950);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );
        actions.setOpaque(false);
        actions.add(close);

        content.add(actions, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PINK_300);
        wrapper.setBorder(BorderFactory.createLineBorder(PINK_300));
        wrapper.add(line, BorderLayout.WEST);
        wrapper.add(content, BorderLayout.CENTER);

        close.addActionListener(e -> dialog.dispose());

        dialog.setContentPane(wrapper);
        dialog.getRootPane().setDefaultButton(close);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(360, dialog.getHeight()));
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

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PINK_50);
        content.setBorder(new EmptyBorder(25, 28, 24, 28));

        content.add(createCard(title, message), BorderLayout.CENTER);

        PillButton cancel = new PillButton(
                cancelText == null ? "Cancel" : cancelText,
                14f, 20, 10
        ).style(Color.WHITE, PINK_800, PINK_300, PINK_100);

        PillButton accept = new PillButton(
                confirmText == null ? "Confirm" : confirmText,
                14f, 22, 10
        ).style(PINK_800, Color.WHITE, null, PINK_950);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(accept);

        content.add(actions, BorderLayout.SOUTH);

        cancel.addActionListener(e -> dialog.dispose());accept.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PINK_300);
        wrapper.setBorder(BorderFactory.createLineBorder(PINK_300));
        wrapper.add(content, BorderLayout.CENTER);

        dialog.setContentPane(wrapper);
        dialog.getRootPane().setDefaultButton(accept);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(390, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return confirmed[0];
    }

    // ===================== Dialog Content =====================

    private static JPanel createCard(
            String title,
            String message) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 14)
        );
        panel.setBackground(PINK_50);

        JLabel heading = label(
                title,
                heading(23f),
                PINK_900
        );

        JTextArea description = new JTextArea(
                message == null ? "" : message
        );

        description.setFont(text(15f));
        description.setForeground(PINK_800);
        description.setBackground(PINK_50);
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(null);
        description.setOpaque(false);

        description.setColumns(32);
        description.setRows(
                Math.max(2, Math.min(8,
                        message == null
                                ? 2
                                : message.split("\n", -1).length + 1))
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(description, BorderLayout.CENTER);

        return panel;
    }
}