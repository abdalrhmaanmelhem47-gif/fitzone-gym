package com.fitzone.ui;

import com.fitzone.AppContext;
import com.fitzone.exception.GymException;
import com.fitzone.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** R2: staff login screen. */
public class LoginFrame extends JFrame {

    private final AppContext app;
    private final JTextField username = new JTextField("admin", 16);
    private final JPasswordField password = new JPasswordField(16);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame(AppContext app) {
        super("FitZone Gym - Login");
        this.app = app;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setContentPane(buildContent());
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildContent() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("FitZone Gym", SwingConstants.CENTER);
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(UiTheme.PRIMARY);
        c.gridwidth = 2;
        panel.add(title, c);

        JLabel subtitle = new JLabel("Staff sign in", SwingConstants.CENTER);
        c.gridy = 1;
        panel.add(subtitle, c);

        c.gridwidth = 1;
        c.gridy = 2;
        panel.add(new JLabel("Username"), c);
        c.gridx = 1;
        panel.add(username, c);
        c.gridx = 0;
        c.gridy = 3;
        panel.add(new JLabel("Password"), c);
        c.gridx = 1;
        panel.add(password, c);

        JButton login = new JButton("Login");
        login.setBackground(UiTheme.PRIMARY);
        login.setForeground(Color.WHITE);
        login.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(login);
        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        panel.add(login, c);

        message.setForeground(UiTheme.ERROR);
        c.gridy = 5;
        panel.add(message, c);
        return panel;
    }

    private void attemptLogin() {
        try {
            User user = app.auth().login(username.getText().trim(), new String(password.getPassword()));
            new MainFrame(app, user).setVisible(true);
            dispose();
        } catch (GymException ex) {
            message.setText(ex.getMessage());
            password.setText("");
        }
    }
}
