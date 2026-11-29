
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TransactionHistoryFrame extends JFrame {

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);

    private final String loggedInUser;
    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public TransactionHistoryFrame(String username) {

        this.loggedInUser = username;

        setTitle("Transaction History");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(LIGHT);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Transaction History");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(BLUE);

        JLabel accountLabel = new JLabel("Account: " + loggedInUser);
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(LIGHT);
        topPanel.add(heading);
        topPanel.add(accountLabel);

        String[] columns = {
            "Transaction Type",
            "Amount",
            "Date & Time"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 14));
        transactionTable.setRowHeight(35);
        transactionTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));
        transactionTable.getTableHeader().setBackground(BLUE);
        transactionTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setBackground(BLUE);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);

        JButton backButton = new JButton("Back");
        backButton.setFocusPainted(false);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(LIGHT);
        bottomPanel.add(refreshButton);
        bottomPanel.add(backButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadTransactions());
        backButton.addActionListener(e -> dispose());

        loadTransactions();
    }

    private void loadTransactions() {

        tableModel.setRowCount(0);

        TransactionHistoryDAO dao = new TransactionHistoryDAO();

        List<Object[]> transactions =
                dao.getTransactionHistory(loggedInUser);

        for (Object[] transaction : transactions) {

            tableModel.addRow(new Object[] {
                transaction[0],
                "₹" + transaction[1],
                transaction[2]
            });
        }

        if (transactions.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "No transactions found.");
        }
    }
}
