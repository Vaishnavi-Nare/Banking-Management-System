
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class DepositWithdrawFrame extends JFrame {

    private final String loggedInUser;

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);

    private JLabel balanceLabel;
    private JTextField amountField;

    public DepositWithdrawFrame(String username) {

        this.loggedInUser = username;

        setTitle("Deposit / Withdraw");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(LIGHT);
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("Deposit / Withdraw");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(BLUE);

        JLabel welcome = new JLabel("Account: " + loggedInUser);
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(LIGHT);
        topPanel.add(heading);
        topPanel.add(welcome);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel balanceTitle = new JLabel("Available Balance");
        balanceTitle.setFont(new Font("Arial", Font.PLAIN, 15));
        balanceTitle.setForeground(Color.GRAY);

        balanceLabel = new JLabel("₹0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 28));
        balanceLabel.setForeground(BLUE);

        JLabel amountTitle = new JLabel("Enter Amount");
        amountTitle.setFont(new Font("Arial", Font.BOLD, 14));

        amountField = new JTextField();
        amountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        amountField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton depositButton = new JButton("Deposit");
        depositButton.setBackground(BLUE);
        depositButton.setForeground(Color.WHITE);
        depositButton.setFocusPainted(false);

        JButton withdrawButton = new JButton("Withdraw");
        withdrawButton.setBackground(new Color(190, 65, 65));
        withdrawButton.setForeground(Color.WHITE);
        withdrawButton.setFocusPainted(false);

        JButton backButton = new JButton("Back");
        backButton.setFocusPainted(false);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);

        card.add(balanceTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(balanceLabel);
        card.add(Box.createVerticalStrut(25));
        card.add(amountTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(amountField);
        card.add(Box.createVerticalStrut(25));
        card.add(buttonPanel);
        card.add(Box.createVerticalStrut(15));
        card.add(backButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(card, BorderLayout.CENTER);

        add(mainPanel);

        depositButton.addActionListener(e -> processTransaction(true));
        withdrawButton.addActionListener(e -> processTransaction(false));
        backButton.addActionListener(e -> dispose());

        refreshBalance();
    }

    private void refreshBalance() {

        UserDAO userDAO = new UserDAO();

        BigDecimal balance = userDAO.getUserBalance(loggedInUser);

        balanceLabel.setText("₹" + balance.setScale(2));
    }

    private void processTransaction(boolean isDeposit) {

        try {

            String amountText = amountField.getText().trim();

            if (amountText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter amount.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Enter a valid amount.");
                return;
            }

            if (amount.scale() > 2) {
                JOptionPane.showMessageDialog(this,
                        "Amount can have maximum 2 decimal places.");
                return;
            }

            TransactionDAO transactionDAO = new TransactionDAO();

            boolean success;

            if (isDeposit) {
                success = transactionDAO.depositMoney(loggedInUser, amount);
            } else {
                success = transactionDAO.withdrawMoney(loggedInUser, amount);
            }

            if (success) {

                String message = isDeposit
                        ? "Amount Deposited Successfully!"
                        : "Amount Withdrawn Successfully!";

                JOptionPane.showMessageDialog(this, message);

                amountField.setText("");
                refreshBalance();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Transaction failed. Please check your balance and try again.");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid numeric amount.");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Something went wrong. Please try again.");
        }
    }
}
