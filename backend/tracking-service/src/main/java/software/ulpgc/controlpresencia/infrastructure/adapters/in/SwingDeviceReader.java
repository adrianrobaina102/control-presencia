package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import software.ulpgc.controlpresencia.architecture.ports.in.CardAuthenticator;
import software.ulpgc.controlpresencia.architecture.ports.in.DeviceReader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static software.ulpgc.controlpresencia.infrastructure.adapters.in.SwingTerminalTheme.*;

public class SwingDeviceReader implements DeviceReader {

    private final CardAuthenticator authenticator;
    private String fixedBuildingId = "bld-01";
    private String activeEmployeeId;
    private String lastType = "In";

    private JLabel turnstileStatus;
    private JButton inButton;
    private JButton outButton;
    private JTextField cardIdField;
    private JPasswordField cardPinField;
    private JLabel cardStatus;
    private JButton identifyButton;

    public SwingDeviceReader(CardAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

    @Override
    public String read() {
        return (activeEmployeeId == null ? "" : activeEmployeeId) + ";" + fixedBuildingId + ";" + lastType;
    }

    public void execute(ActionListener listener, String fixedBuildingId) {
        this.fixedBuildingId = fixedBuildingId;
        SwingUtilities.invokeLater(() -> showWindows(listener));
    }

    private void showWindows(ActionListener listener) {
        JFrame turnstile = buildTurnstileFrame(listener);
        JFrame card = buildCardFrame();

        turnstile.setLocationRelativeTo(null);
        Point pos = turnstile.getLocation();
        turnstile.setLocation(pos.x - 190, pos.y);
        card.setLocation(pos.x + 190, pos.y);

        turnstile.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                card.dispose();
            }
        });

        turnstile.setVisible(true);
        card.setVisible(true);
    }

    private JFrame buildTurnstileFrame(ActionListener listener) {
        JFrame frame = new JFrame("Torno Físico — " + fixedBuildingId);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(360, 220);
        frame.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("Torno Físico · Sede " + fixedBuildingId, SwingConstants.CENTER);
        title.setForeground(TEXT);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));

        turnstileStatus = statusBox("Esperando tarjeta...");

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setBackground(BG);
        inButton = styledButton("Entrada (In)", OK_COLOR);
        outButton = styledButton("Salida (Out)", ERR_COLOR);
        setTurnstileButtonsEnabled(false);

        ActionListener clockHandler = e -> onTurnstileClock(e, listener);
        inButton.addActionListener(clockHandler);
        outButton.addActionListener(clockHandler);
        buttons.add(inButton);
        buttons.add(outButton);

        root.add(title, BorderLayout.NORTH);
        root.add(turnstileStatus, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        frame.setContentPane(root);
        return frame;
    }

    private JFrame buildCardFrame() {
        JFrame frame = new JFrame("Tarjeta NFC");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(340, 310);
        frame.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel form = new JPanel(new GridLayout(4, 1, 6, 6));
        form.setBackground(SURFACE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        cardIdField = styledField("");
        cardPinField = new JPasswordField();
        styleInput(cardPinField);
        form.add(mutedLabel("ID de Empleado"));
        form.add(cardIdField);
        form.add(mutedLabel("PIN / Contraseña"));
        form.add(cardPinField);

        identifyButton = styledButton("Identificar Tarjeta", PRIMARY);
        identifyButton.addActionListener(_ -> onIdentifyCard());
        cardStatus = statusBox("Introduce tus credenciales");

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(BG);
        south.add(identifyButton, BorderLayout.NORTH);
        south.add(cardStatus, BorderLayout.SOUTH);

        root.add(form, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        frame.setContentPane(root);
        return frame;
    }

    private void onIdentifyCard() {
        String empId = cardIdField.getText().trim();
        String pin = new String(cardPinField.getPassword());
        if (empId.isEmpty() || pin.isEmpty()) {
            flash(cardStatus, "Introduce ID y PIN", ERR_COLOR);
            return;
        }

        identifyButton.setEnabled(false);
        cardStatus.setText("Validando tarjeta...");
        authenticator.authenticate(empId, pin)
                .thenAccept(ok -> SwingUtilities.invokeLater(() -> onCardAuthResult(ok, empId)));
    }

    private void onCardAuthResult(boolean ok, String empId) {
        identifyButton.setEnabled(true);
        cardPinField.setText("");
        if (!ok) {
            flash(cardStatus, "Credenciales inválidas", ERR_COLOR);
            return;
        }
        Toolkit.getDefaultToolkit().beep();
        activeEmployeeId = empId;
        setTurnstileButtonsEnabled(true);
        flash(cardStatus, "Tarjeta lista en torno", OK_COLOR);
        turnstileStatus.setText("Tarjeta activa: " + empId);
        turnstileStatus.setForeground(Color.WHITE);
        turnstileStatus.setBackground(PRIMARY);
    }

    private void onTurnstileClock(ActionEvent e, ActionListener listener) {
        if (activeEmployeeId == null) return;
        lastType = (e.getSource() == inButton) ? "In" : "Out";
        if (listener != null) listener.actionPerformed(e);

        String clocked = activeEmployeeId + " (" + lastType + ")";
        activeEmployeeId = null;
        setTurnstileButtonsEnabled(false);
        flash(turnstileStatus, "Fichado: " + clocked, OK_COLOR);
    }

    private void setTurnstileButtonsEnabled(boolean enabled) {
        inButton.setEnabled(enabled);
        outButton.setEnabled(enabled);
    }

    private void flash(JLabel label, String text, Color color) {
        label.setText(text);
        label.setForeground(Color.WHITE);
        label.setBackground(color);
        Timer timer = new Timer(1800, _ -> {
            label.setForeground(MUTED);
            label.setBackground(SURFACE);
            if (label == turnstileStatus && activeEmployeeId == null) {
                label.setText("Esperando tarjeta...");
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}
