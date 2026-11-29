
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ProfileFrame extends JFrame {

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);
    private final Color TEXT = new Color(45, 55, 72);

    private JTextField fullNameField;
    private JTextField usernameField;
    private JTextField emailField;

    private String loggedInUsername;

    public ProfileFrame(String username) {

        this.loggedInUsername = username;

        setTitle("SMART BANKING - My Profile");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel heading = new JLabel("My Profile");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(TEXT);

        JPanel form = new JPanel(new GridLayout(5, 2, 15, 20));
        form.setOpaque(false);

        fullNameField = new JTextField();
        usernameField = new JTextField();
        emailField = new JTextField();

        fullNameField.setEditable(false);
        usernameField.setEditable(false);

        addField(form, "Full Name", fullNameField);
        addField(form, "Username", usernameField);
        addField(form, "Account Number", new JLabel("1234567890"));
        addField(form, "Account Type", new JLabel("Savings Account"));
        addField(form, "Email Address", emailField);

        JButton updateButton = new JButton("Update Profile");
        updateButton.setBackground(BLUE);
        updateButton.setForeground(Color.WHITE);
        updateButton.setFocusPainted(false);

        updateButton.addActionListener(e -> updateProfile());

        JButton backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttons.setOpaque(false);
        buttons.add(updateButton);
        buttons.add(backButton);

        main.add(heading, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        loadProfile();
    }

    private void addField(JPanel panel, String label, JComponent field) {

        JLabel name = new JLabel(label);
        name.setFont(new Font("Arial", Font.BOLD, 14));
        name.setForeground(TEXT);

        if (field instanceof JTextField) {
            field.setFont(new Font("Arial", Font.PLAIN, 14));
        } else {
            ((JLabel) field).setFont(new Font("Arial", Font.PLAIN, 14));
        }

        panel.add(name);
        panel.add(field);
    }

    private void loadProfile() {

        UserDAO dao = new UserDAO();
        String[] profile = dao.getUserProfile(loggedInUsername);

        if (profile != null) {
            fullNameField.setText(profile[0]);
            usernameField.setText(profile[1]);
            emailField.setText(profile[2] == null ? "" : profile[2]);
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load profile details."
            );
        }
    }

    private void updateProfile() {

        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email address.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
            return;
        }

        UserDAO dao = new UserDAO();

        if (dao.updateUserEmail(loggedInUsername, email)) {
            JOptionPane.showMessageDialog(
                this,
                "Profile Updated Successfully!"
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Unable to update profile. Please try again."
            );
        }
    }
}
