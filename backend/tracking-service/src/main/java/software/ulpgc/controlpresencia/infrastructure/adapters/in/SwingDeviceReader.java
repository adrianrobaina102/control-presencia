package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import software.ulpgc.controlpresencia.architecture.ports.in.CardAuthenticator;
import software.ulpgc.controlpresencia.architecture.ports.in.DeviceReader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class SwingDeviceReader implements DeviceReader {
    private final CardAuthenticator authenticator;
    private String fixedBuildingId = "bld-01";
    private String activeEmployeeId;
    private String lastType = "In";
    private TurnstileFrame turnstile;
    private CardReaderFrame card;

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
        turnstile = new TurnstileFrame(fixedBuildingId, type -> onClock(type, listener));
        card = new CardReaderFrame(this::onIdentify);
        turnstile.setLocationRelativeTo(null);
        Point pos = turnstile.getLocation();
        turnstile.setLocation(pos.x - 190, pos.y);
        card.setLocation(pos.x + 190, pos.y);
        turnstile.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { card.dispose(); }
        });
        turnstile.setVisible(true);
        card.setVisible(true);
    }

    private void onIdentify(String empId, String pin) {
        authenticator.authenticate(empId, pin).thenAccept(ok -> SwingUtilities.invokeLater(() -> {
            card.showResult(ok);
            if (!ok) return;
            Toolkit.getDefaultToolkit().beep();
            activeEmployeeId = empId;
            turnstile.setReady(empId);
        }));
    }

    private void onClock(String type, ActionListener listener) {
        if (activeEmployeeId == null) return;
        lastType = type;
        if (listener != null) listener.actionPerformed(new ActionEvent(turnstile, ActionEvent.ACTION_PERFORMED, type));
        String clocked = activeEmployeeId + " (" + type + ")";
        activeEmployeeId = null;
        turnstile.showClocked(clocked);
    }
}
