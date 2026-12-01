package software.ulpgc.controlpresencia.infrastructure.adapters.in;

import software.ulpgc.controlpresencia.architecture.ports.in.DeviceReader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class SwingDeviceReader implements DeviceReader {
    private JTextField employeeField;
    private JTextField buildingField;
    private JLabel statusLabel;
    private String lastType = "In";

    @Override
    public String read() {

        return employeeField.getText().trim() + ";" +  buildingField.getText().trim() + ";" + lastType;
    }

    public void execute(ActionListener listener) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Lector de Presencia");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(340, 180);
            JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            frame.setContentPane(panel);

            employeeField = new JTextField("emp-01");
            buildingField = new JTextField("bld-01");
            statusLabel = new JLabel("Listo");

            JButton inButton = new JButton("Entrada (In)");
            JButton outButton = new JButton("Salida (Out)");

            ActionListener handleAttendance = e -> {
                String type = (e.getSource() == inButton) ? "In" : "Out";
                lastType = type;
                statusLabel.setText("Último: " + type + " (" + employeeField.getText().trim() + ")");
                if (listener != null) {
                    listener.actionPerformed(e);
                }
            };

            inButton.addActionListener(handleAttendance);
            outButton.addActionListener(handleAttendance);

            frame.add(new JLabel("Empleado:"));
            frame.add(employeeField);
            frame.add(new JLabel("Edificio:"));
            frame.add(buildingField);
            frame.add(inButton);
            frame.add(outButton);
            frame.add(new JLabel("Estado:"));
            frame.add(statusLabel);

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });

    }
}
