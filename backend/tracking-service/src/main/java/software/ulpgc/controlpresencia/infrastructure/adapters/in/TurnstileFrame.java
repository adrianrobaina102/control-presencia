package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import static software.ulpgc.controlpresencia.infrastructure.adapters.in.SwingTerminalTheme.*;

final class TurnstileFrame extends JFrame {
    private final JLabel status = statusBox("Esperando tarjeta...");
    private final JButton inButton = styledButton("Entrada (In)", OK_COLOR);
    private final JButton outButton = styledButton("Salida (Out)", ERR_COLOR);

    TurnstileFrame(String buildingId, Consumer<String> onClock) {
        super("Torno Físico — " + buildingId);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(360, 220);
        setResizable(false);
        setButtonsEnabled(false);
        inButton.addActionListener(_ -> onClock.accept("In"));
        outButton.addActionListener(_ -> onClock.accept("Out"));
        setContentPane(buildRoot(buildingId));
    }

    private JPanel buildRoot(String buildingId) {
        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel title = new JLabel("Torno Físico · Sede " + buildingId, SwingConstants.CENTER);
        title.setForeground(TEXT);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setBackground(BG);
        buttons.add(inButton);
        buttons.add(outButton);
        root.add(title, BorderLayout.NORTH);
        root.add(status, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        return root;
    }

    void setReady(String empId) {
        setButtonsEnabled(true);
        status.setText("Tarjeta activa: " + empId);
        status.setForeground(Color.WHITE);
        status.setBackground(PRIMARY);
    }

    void showClocked(String clocked) {
        setButtonsEnabled(false);
        flash(status, "Fichado: " + clocked, OK_COLOR, "Esperando tarjeta...");
    }

    private void setButtonsEnabled(boolean enabled) {
        inButton.setEnabled(enabled);
        outButton.setEnabled(enabled);
    }
}
