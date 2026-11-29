
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public LoginFrame() {
        setTitle("Banking Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createRegisterPanel(), "REGISTER");
        mainPanel.add(createForgotPasswordPanel(), "FORGOT");

        add(mainPanel);
    }

    private JPanel createLoginPanel() {

        JPanel page = new JPanel(new GridLayout(1, 2));

        JPanel left = new JPanel();
        left.setBackground(BLUE);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(110, 45, 50, 35));

        JLabel brand = new JLabel("SMART BANKING");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel welcome = new JLabel(
            "<html>Banking Made<br>Simple & Secure</html>"
        );
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Arial", Font.BOLD, 27));

        JLabel message = new JLabel(
            "<html>Simple Banking.<br>Smarter Living.</html>"
        );
        message.setForeground(new Color(220, 230, 245));
        message.setFont(new Font("Arial", Font.PLAIN, 16));

        left.add(brand);
        left.add(Box.createVerticalStrut(75));
        left.add(welcome);
        left.add(Box.createVerticalStrut(20));
        left.add(message);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(35, 35, 35, 35));

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(BLUE);

        JLabel subtitle = new JLabel("Login to your account");
        subtitle.setForeground(Color.GRAY);

        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();

        styleField(username);
        styleField(password);

        JButton login = new JButton("LOGIN");
        styleButton(login);

        JButton forgot = new JButton("Forgot Password?");
        forgot.setForeground(BLUE);
        forgot.setBackground(Color.WHITE);
        forgot.setBorderPainted(false);
        forgot.setFocusPainted(false);
        forgot.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton register = new JButton("Create New Account");
        register.setForeground(BLUE);
        register.setBackground(Color.WHITE);
        register.setBorderPainted(false);
        register.setFocusPainted(false);
        register.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(10));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(35));
        form.add(new JLabel("Username"));
        form.add(Box.createVerticalStrut(8));
        form.add(username);
        form.add(Box.createVerticalStrut(20));
        form.add(new JLabel("Password"));
        form.add(Box.createVerticalStrut(8));
        form.add(password);
        form.add(Box.createVerticalStrut(10));
        form.add(forgot);
        form.add(Box.createVerticalStrut(15));
        form.add(login);
        form.add(Box.createVerticalStrut(15));
        form.add(register);

        right.add(form);

        register.addActionListener(e ->
            cardLayout.show(mainPanel, "REGISTER")
        );

        forgot.addActionListener(e ->
            cardLayout.show(mainPanel, "FORGOT")
        );

        login.addActionListener(e -> {

            String user = username.getText().trim();
            String pass = new String(password.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                    "Please enter username and password.");

            } else {

                UserDAO userDAO = new UserDAO();

                if (userDAO.loginUser(user, pass)) {

                    DashboardFrame dashboard = new DashboardFrame(user);
                    dashboard.setVisible(true);
                    dispose();

                } else {

                    JOptionPane.showMessageDialog(this,
                        "Invalid username or password.");
                }
            }
        });

        page.add(left);
        page.add(right);

        return page;
    }

    private JPanel createRegisterPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(30, 40, 30, 40));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(BLUE);

        JTextField name = new JTextField();
        JTextField username = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();

        styleField(name);
        styleField(username);
        styleField(email);
        styleField(password);

        JButton register = new JButton("REGISTER");
        styleButton(register);

        JButton back = new JButton("Back to Login");
        back.setForeground(BLUE);
        back.setBackground(Color.WHITE);
        back.setBorderPainted(false);
        back.setFocusPainted(false);

        form.add(title);
        form.add(Box.createVerticalStrut(20));

        addRegisterField(form, "Full Name", name);
        addRegisterField(form, "Username", username);
        addRegisterField(form, "Email", email);
        addRegisterField(form, "Password", password);

        form.add(Box.createVerticalStrut(15));
        form.add(register);
        form.add(back);

        panel.add(form);

        back.addActionListener(e ->
            cardLayout.show(mainPanel, "LOGIN")
        );

        register.addActionListener(e -> {

            String fullName = name.getText().trim();
            String user = username.getText().trim();
            String mail = email.getText().trim();
            String pass = new String(password.getPassword());

            if (fullName.isEmpty() || user.isEmpty()
                    || mail.isEmpty() || pass.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");

            } else {

                UserDAO userDAO = new UserDAO();

                if (userDAO.registerUser(fullName, user, mail, pass)) {

                    JOptionPane.showMessageDialog(this,
                        "Account created successfully!");

                    cardLayout.show(mainPanel, "LOGIN");

                } else {

                    JOptionPane.showMessageDialog(this,
                        "Registration failed. Username may already exist.");
                }
            }
        });

        return panel;
    }

    private JPanel createForgotPasswordPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(35, 45, 35, 45));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Forgot Password");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(BLUE);

        JLabel subtitle = new JLabel(
            "Verify your registered account details"
        );
        subtitle.setForeground(Color.GRAY);

        JTextField username = new JTextField();
        JTextField email = new JTextField();
        JPasswordField newPassword = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();

        styleField(username);
        styleField(email);
        styleField(newPassword);
        styleField(confirmPassword);

        JButton reset = new JButton("RESET PASSWORD");
        styleButton(reset);

        JButton back = new JButton("Back to Login");
        back.setForeground(BLUE);
        back.setBackground(Color.WHITE);
        back.setBorderPainted(false);
        back.setFocusPainted(false);

        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(20));

        addRegisterField(form, "Username", username);
        addRegisterField(form, "Registered Email", email);
        addRegisterField(form, "New Password", newPassword);
        addRegisterField(form, "Confirm New Password", confirmPassword);

        form.add(Box.createVerticalStrut(10));
        form.add(reset);
        form.add(back);

        panel.add(form);

        back.addActionListener(e ->
            cardLayout.show(mainPanel, "LOGIN")
        );

        reset.addActionListener(e -> {

            String user = username.getText().trim();
            String mail = email.getText().trim();
            String newPass = new String(newPassword.getPassword());
            String confirm = new String(confirmPassword.getPassword());

            if (user.isEmpty() || mail.isEmpty()
                    || newPass.isEmpty() || confirm.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                    "Please fill all fields.");
                return;
            }

            if (newPass.length() < 6) {
                JOptionPane.showMessageDialog(this,
                    "Password must contain at least 6 characters.");
                return;
            }

            if (!newPass.equals(confirm)) {
                JOptionPane.showMessageDialog(this,
                    "Passwords do not match.");
                return;
            }

            UserDAO dao = new UserDAO();

            if (dao.resetPassword(user, mail, newPass)) {

                JOptionPane.showMessageDialog(this,
                    "Password reset successfully!");

                cardLayout.show(mainPanel, "LOGIN");

            } else {

                JOptionPane.showMessageDialog(this,
                    "Username or registered email is incorrect.");
            }
        });

        return panel;
    }

    private void addRegisterField(
        JPanel form, String label, JComponent field
    ) {
        form.add(new JLabel(label));
        form.add(Box.createVerticalStrut(5));
        form.add(field);
        form.add(Box.createVerticalStrut(12));
    }

    private void styleField(JComponent field) {
        field.setPreferredSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(350, 42));
        field.setFont(new Font("Arial", Font.PLAIN, 15));
    }

    private void styleButton(JButton button) {
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(350, 45));
    }
}
