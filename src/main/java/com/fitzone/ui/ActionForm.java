package com.fitzone.ui;

import com.fitzone.exception.GymException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A titled card with input fields, one action button and a coloured result line.
 * Field specs: "Label" (text), "Label=default" (text with default), "Label?" (checkbox).
 */
public class ActionForm extends JPanel {

    private final Map<String, JComponent> inputs = new LinkedHashMap<>();
    private final JLabel result = new JLabel(" ");

    public ActionForm(String title, String buttonText, String[] fieldSpecs, FormAction action, Runnable onSuccess) {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UiTheme.PRIMARY, 1, true), title),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        for (String spec : fieldSpecs) {
            c.gridy = row++;
            if (spec.endsWith("?")) {
                String name = spec.substring(0, spec.length() - 1);
                JCheckBox box = new JCheckBox(name);
                inputs.put(name, box);
                c.gridx = 1;
                c.weightx = 1;
                add(box, c);
            } else {
                String[] parts = spec.split("=", 2);
                JTextField field = new JTextField(parts.length > 1 ? parts[1] : "", 14);
                inputs.put(parts[0], field);
                c.gridx = 0;
                c.weightx = 0;
                add(new JLabel(parts[0]), c);
                c.gridx = 1;
                c.weightx = 1;
                add(field, c);
            }
        }
        JButton button = new JButton(buttonText);
        button.setBackground(UiTheme.PRIMARY);
        button.setForeground(java.awt.Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.addActionListener(e -> execute(action, onSuccess));
        c.gridy = row++;
        c.gridx = 0;
        c.gridwidth = 2;
        add(button, c);
        c.gridy = row;
        add(result, c);
    }

    private void execute(FormAction action, Runnable onSuccess) {
        try {
            String message = action.run(new FormValues(readValues()));
            show(message, true);
            if (onSuccess != null) {
                onSuccess.run();
            }
        } catch (GymException ex) {
            show(ex.getMessage(), false);
        } catch (NumberFormatException ex) {
            show("Please enter a valid number", false);
        } catch (DateTimeParseException ex) {
            show("Use the date format yyyy-MM-dd (time: yyyy-MM-dd HH:mm)", false);
        }
    }

    private Map<String, String> readValues() {
        Map<String, String> values = new LinkedHashMap<>();
        inputs.forEach((name, input) -> values.put(name, input instanceof JCheckBox box
                ? String.valueOf(box.isSelected())
                : ((JTextField) input).getText()));
        return values;
    }

    private void show(String message, boolean success) {
        result.setForeground(success ? UiTheme.SUCCESS : UiTheme.ERROR);
        result.setText((success ? "✔ " : "✖ ") + message);
    }
}
