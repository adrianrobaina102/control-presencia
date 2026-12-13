package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import javax.swing.*;
import java.awt.*;

final class SwingTerminalTheme {
    static final Color BG = new Color(15, 23, 42);
    static final Color SURFACE = new Color(30, 41, 59);
    static final Color BORDER = new Color(51, 65, 85);
    static final Color TEXT = new Color(241, 245, 249);
    static final Color MUTED = new Color(148, 163, 184);
    static final Color PRIMARY = new Color(59, 130, 246);
    static final Color OK_COLOR = new Color(22, 163, 74);
    static final Color ERR_COLOR = new Color(220, 38, 38);

    private SwingTerminalTheme() {}

    static JLabel statusBox(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(SURFACE);
        label.setForeground(MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return label;
    }

    static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        return label;
    }

    static JTextField styledField(String initial) {
        JTextField field = new JTextField(initial);
        styleInput(field);
        return field;
    }

    static void styleInput(JTextField field) {
        field.setBackground(BG);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    static JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    static void flash(JLabel label, String text, Color color, String fallbackText) {
        label.setText(text);
        label.setForeground(Color.WHITE);
        label.setBackground(color);
        Timer timer = new Timer(1800, _ -> {
            label.setForeground(MUTED);
            label.setBackground(SURFACE);
            if (fallbackText != null) label.setText(fallbackText);
        });
        timer.setRepeats(false);
        timer.start();
    }
}
