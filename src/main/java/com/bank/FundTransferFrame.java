
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class FundTransferFrame extends JFrame {

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);
    private final Color TEXT = new Color(45, 55, 72);

    private JTextField receiverField;
    private JTextField amountField;

    private String loggedInUsername;

    public FundTransferFrame(String username) {

        this.loggedInUsername = username;

        setTitle("SMART BANKING - Fund Transfer");
        setSize(600, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel heading = new JLabel("Fund Transfer");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(TEXT);

        JPanel form = new JPanel(new GridLayout(4, 1, 10, 15));
        form.setOpaque(false);

        JLabel fromLabel = new JLabel("From Account");
        fromLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel fromAccount = new JLabel(loggedInUsername);
        fromAccount.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel toLabel = new JLabel("Receiver Username");
        toLabel.setFont(new Font("Arial", Font.BOLD, 14));

        receiverField = new JTextField();
        receiverField.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel amountLabel = new JLabel("Transfer Amount (₹)");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));

        amountField = new JTextField();
        amountField.setFont(new Font("Arial", Font.PLAIN, 15));

        form.add(fromLabel);
        form.add(fromAccount);
        form.add(toLabel);
        form.add(receiverField);

        JPanel amountPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        amountPanel.setOpaque(false);
        amountPanel.add(amountLabel);
        amountPanel.add(amountField);

        JButton transferButton = new JButton("Transfer Money");
        transferButton.setBackground(BLUE);
        transferButton.setForeground(Color.WHITE);
        transferButton.setFont(new Font("Arial", Font.BOLD, 15));
        transferButton.setFocusPainted(false);

        transferButton.addActionListener(e -> transferMoney());

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBackground(Color.WHITE);
        backButton.setForeground(BLUE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttons.setOpaque(false);
        buttons.add(transferButton);
        buttons.add(backButton);

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);
        center.add(form, BorderLayout.NORTH);
        center.add(amountPanel, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        main.add(heading, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        add(main);
    }

    private void transferMoney() {

        String receiver = receiverField.getText().trim();
        String amountText = amountField.getText().trim();

        if (receiver.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        if (receiver.equalsIgnoreCase(loggedInUsername)) {
            JOptionPane.showMessageDialog(
                this, "You cannot transfer money to your own account."
            );
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountText);

            if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2) {
                JOptionPane.showMessageDialog(
                    this, "Enter a valid amount with maximum 2 decimal places."
                );
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Transfer ₹" + amount + " to " + receiver + "?",
                "Confirm Transfer",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            TransferDAO dao = new TransferDAO();

            if (dao.transferMoney(loggedInUsername, receiver, amount)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Transfer Successful!\n\n"
                    + "To: " + receiver
                    + "\nAmount: ₹" + amount
                );

                receiverField.setText("");
                amountField.setText("");

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Transfer failed!\nPlease check receiver username and available balance."
                );
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid amount in numbers."
            );
        }
    }
}
