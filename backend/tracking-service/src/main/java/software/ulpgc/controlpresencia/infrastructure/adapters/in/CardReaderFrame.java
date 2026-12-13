package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import javax.swing.*;
import java.awt.*;
import java.util.function.BiConsumer;

import static software.ulpgc.controlpresencia.infrastructure.adapters.in.SwingTerminalTheme.*;

final class CardReaderFrame extends JFrame {
    private final JTextField idField = styledField("");
    private final JPasswordField pinField = new JPasswordField();
    private final JButton identifyButton = styledButton("Identificar Tarjeta", PRIMARY);
    private final JLabel status = statusBox("Introduce tus credenciales");

    CardReaderFrame(BiConsumer<String, String> onIdentify) {
        super("Tarjeta NFC");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(340, 310);
        setResizable(false);
        styleInput(pinField);
        identifyButton.addActionListener(_ -> submit(onIdentify));
        setContentPane(buildRoot());
    }

    private JPanel buildRoot() {
        JPanel form = new JPanel(new GridLayout(4, 1, 6, 6));
        form.setBackground(SURFACE);
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        form.add(mutedLabel("ID de Empleado"));
        form.add(idField);
        form.add(mutedLabel("PIN / Contraseña"));
        form.add(pinField);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setBackground(BG);
        south.add(identifyButton, BorderLayout.NORTH);
        south.add(status, BorderLayout.SOUTH);
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        root.add(form, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        return root;
    }

    private void submit(BiConsumer<String, String> onIdentify) {
        String id = idField.getText().trim();
        String pin = new String(pinField.getPassword());
        if (id.isEmpty() || pin.isEmpty()) {
            flash(status, "Introduce ID y PIN", ERR_COLOR, null);
            return;
        }
        identifyButton.setEnabled(false);
        status.setText("Validando tarjeta...");
        onIdentify.accept(id, pin);
    }

    void showResult(boolean ok) {
        identifyButton.setEnabled(true);
        pinField.setText("");
        flash(status, ok ? "Tarjeta lista en torno" : "Credenciales inválidas", ok ? OK_COLOR : ERR_COLOR, null);
    }
}
