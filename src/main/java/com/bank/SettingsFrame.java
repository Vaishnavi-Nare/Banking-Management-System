
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SettingsFrame extends JFrame {

    private final Color BLUE = new Color(25, 65, 120);
    private final Color LIGHT = new Color(245, 248, 252);

    private final String username;

    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public SettingsFrame(String username) {

        this.username = username;

        setTitle("Settings - Smart Banking");
        setSize(550, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Settings");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(BLUE);

        JLabel subtitle = new JLabel("Manage your account settings");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel passwordHeading = new JLabel("Change Password");
        passwordHeading.setFont(new Font("Arial", Font.BOLD, 19));
        passwordHeading.setForeground(BLUE);

        currentPasswordField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        styleField(currentPasswordField);
        styleField(newPasswordField);
        styleField(confirmPasswordField);

        JCheckBox showPassword = new JCheckBox("Show Password");
        showPassword.setBackground(Color.WHITE);

        showPassword.addActionListener(e -> {
            char value = showPassword.isSelected() ? (char) 0 : '•';

            currentPasswordField.setEchoChar(value);
            newPasswordField.setEchoChar(value);
            confirmPasswordField.setEchoChar(value);
        });

        JButton changeButton = new JButton("Change Password");
        changeButton.setBackground(BLUE);
        changeButton.setForeground(Color.WHITE);
        changeButton.setFont(new Font("Arial", Font.BOLD, 14));
        changeButton.setFocusPainted(false);
        changeButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        changeButton.addActionListener(e -> changePassword());

        JCheckBox darkMode = new JCheckBox("Enable Dark Mode");
        darkMode.setBackground(Color.WHITE);
        darkMode.setFont(new Font("Arial", Font.PLAIN, 14));

        darkMode.addActionListener(e -> {

            if (darkMode.isSelected()) {
                panel.setBackground(new Color(35, 35, 35));
                heading.setForeground(Color.WHITE);
                subtitle.setForeground(Color.WHITE);
                passwordHeading.setForeground(new Color(160, 190, 255));
                showPassword.setBackground(new Color(35, 35, 35));
                showPassword.setForeground(Color.WHITE);
                darkMode.setBackground(new Color(35, 35, 35));
                darkMode.setForeground(Color.WHITE);
            } else {
                panel.setBackground(Color.WHITE);
                heading.setForeground(BLUE);
                subtitle.setForeground(Color.BLACK);
                passwordHeading.setForeground(BLUE);
                showPassword.setBackground(Color.WHITE);
                showPassword.setForeground(Color.BLACK);
                darkMode.setBackground(Color.WHITE);
                darkMode.setForeground(Color.BLACK);
            }
        });

        JButton backButton = new JButton("Back");
        backButton.setBackground(new Color(230, 235, 242));
        backButton.setFocusPainted(false);
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.addActionListener(e -> dispose());

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(25));

        panel.add(passwordHeading);
        panel.add(Box.createVerticalStrut(15));

        addField(panel, "Current Password", currentPasswordField);
        addField(panel, "New Password", newPasswordField);
        addField(panel, "Confirm New Password", confirmPasswordField);

        panel.add(showPassword);
        panel.add(Box.createVerticalStrut(15));
        panel.add(changeButton);

        panel.add(Box.createVerticalStrut(25));
        panel.add(darkMode);
        panel.add(Box.createVerticalStrut(15));
        panel.add(backButton);

        add(panel);
    }

    private void styleField(JPasswordField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 230)),
                new EmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void addField(JPanel panel, String label,
                          JPasswordField field) {

        JLabel text = new JLabel(label);
        text.setFont(new Font("Arial", Font.BOLD, 13));
        text.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(text);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void changePassword() {

        String current = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all password fields.");
            return;
        }

        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "New password must contain at least 6 characters.");
            return;
        }

        if (!newPass.equals(confirm)) {
            JOptionPane.showMessageDialog(this,
                    "New password and confirm password do not match.");
            return;
        }

        if (current.equals(newPass)) {
            JOptionPane.showMessageDialog(this,
                    "New password must be different from current password.");
            return;
        }

        UserDAO dao = new UserDAO();

        if (dao.changePassword(username, current, newPass)) {

            JOptionPane.showMessageDialog(this,
                    "Password changed successfully!");

            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");

        } else {
            JOptionPane.showMessageDialog(this,
                    "Current password is incorrect or update failed.");
        }
    }
}
