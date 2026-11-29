
package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.math.BigDecimal;
import java.util.List;

public class DashboardFrame extends JFrame {

    private String loggedInUser;

    private JLabel balanceValue;
    private JLabel depositValue;
    private JLabel withdrawalValue;

    private JPanel dashboardContainer;

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);
    private final Color TEXT = new Color(45, 55, 72);

    public DashboardFrame(String username) {

        this.loggedInUser = username;

        setTitle("SMART BANKING - Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(LIGHT);

        main.add(createSidebar(), BorderLayout.WEST);

        dashboardContainer = createDashboard();
        main.add(dashboardContainer, BorderLayout.CENTER);

        add(main);

        loadBalance();
        loadDashboardAmounts();
    }

    private void refreshDashboard() {

        dashboardContainer.removeAll();

        dashboardContainer.add(
                createDashboard(),
                BorderLayout.CENTER
        );

        loadBalance();
        loadDashboardAmounts();

        dashboardContainer.revalidate();
        dashboardContainer.repaint();
    }

    private void openChild(JFrame frame) {

        frame.addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent e) {
                refreshDashboard();
            }
        });

        frame.setVisible(true);
    }

    private void loadBalance() {

        UserDAO userDAO = new UserDAO();

        BigDecimal balance =
                userDAO.getUserBalance(loggedInUser);

        if (balanceValue != null && balance != null) {
            balanceValue.setText("₹" + balance.setScale(2));
        }
    }

    private void loadDashboardAmounts() {

        TransactionHistoryDAO dao = new TransactionHistoryDAO();

        BigDecimal deposits =
                dao.getTotalDeposits(loggedInUser);

        BigDecimal withdrawals =
                dao.getTotalWithdrawals(loggedInUser);

        if (depositValue != null && deposits != null) {
            depositValue.setText("₹" + deposits.setScale(2));
        }

        if (withdrawalValue != null && withdrawals != null) {
            withdrawalValue.setText("₹" + withdrawals.setScale(2));
        }
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setBackground(BLUE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(35, 20, 25, 20));

        JLabel brand = new JLabel("SMART BANKING");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Arial", Font.BOLD, 20));

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(55));

        String[] menu = {
            "Overview",
            "Deposit / Withdraw",
            "Transactions",
            "Fund Transfer",
            "Profile",
            "Settings",
            "Logout"
        };

        for (String item : menu) {

            JButton button = new JButton(item);
            button.setForeground(Color.WHITE);
            button.setBackground(BLUE);
            button.setFont(new Font("Arial", Font.PLAIN, 15));
            button.setBorder(new EmptyBorder(13, 10, 13, 10));
            button.setFocusPainted(false);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setMaximumSize(new Dimension(190, 45));

            if (item.equals("Deposit / Withdraw")) {

                button.addActionListener(e -> {

                    DepositWithdrawFrame depositWithdraw =
                            new DepositWithdrawFrame(loggedInUser);

                    openChild(depositWithdraw);
                });
            }

            if (item.equals("Transactions")) {

                button.addActionListener(e -> {

                    TransactionHistoryFrame history =
                            new TransactionHistoryFrame(loggedInUser);

                    openChild(history);
                });
            }

            if (item.equals("Fund Transfer")) {

                button.addActionListener(e -> {

                    FundTransferFrame fundTransfer =
                            new FundTransferFrame(loggedInUser);

                    openChild(fundTransfer);
                });
            }

            if (item.equals("Profile")) {

                button.addActionListener(e -> {

                    ProfileFrame profile =
                            new ProfileFrame(loggedInUser);

                    openChild(profile);
                });
            }

            // Updated Settings with logged-in username
            if (item.equals("Settings")) {

                button.addActionListener(e -> {

                    SettingsFrame settings =
                            new SettingsFrame(loggedInUser);

                    openChild(settings);
                });
            }

            if (item.equals("Logout")) {

                button.addActionListener(e -> {

                    int choice = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to logout?",
                            "Logout",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        new LoginFrame().setVisible(true);
                        dispose();
                    }
                });
            }

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(10));
        }

        return sidebar;
    }

    private JPanel createDashboard() {

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(LIGHT);
        content.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(TEXT);

        JLabel user = new JLabel("Welcome, " + loggedInUser);
        user.setFont(new Font("Arial", Font.PLAIN, 15));
        user.setForeground(Color.GRAY);

        top.add(heading, BorderLayout.WEST);
        top.add(user, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(850, 115));

        cards.add(createCard("Total Balance", "₹0.00"));
        cards.add(createCard("Total Deposits", "₹0.00"));
        cards.add(createCard("Total Withdrawals", "₹0.00"));

        JPanel graph = createGraphPanel();
        graph.setPreferredSize(new Dimension(850, 260));

        JPanel transactions = createTransactionsPanel();
        transactions.setMaximumSize(new Dimension(850, 220));

        center.add(cards);
        center.add(Box.createVerticalStrut(20));
        center.add(graph);
        center.add(Box.createVerticalStrut(20));
        center.add(transactions);

        content.add(top, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        return content;
    }

    private JPanel createCard(String title, String amount) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 15, 15, 15));

        JLabel name = new JLabel(title);
        name.setForeground(Color.GRAY);
        name.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel value = new JLabel(amount);
        value.setForeground(BLUE);
        value.setFont(new Font("Arial", Font.BOLD, 23));

        if (title.equals("Total Balance")) {
            balanceValue = value;
        }

        if (title.equals("Total Deposits")) {
            depositValue = value;
        }

        if (title.equals("Total Withdrawals")) {
            withdrawalValue = value;
        }

        card.add(name);
        card.add(Box.createVerticalStrut(15));
        card.add(value);

        return card;
    }

    private JPanel createGraphPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Financial Activity");
        title.setFont(new Font("Arial", Font.BOLD, 17));
        title.setForeground(TEXT);

        TransactionHistoryDAO dao = new TransactionHistoryDAO();

        List<Object[]> monthlyData =
                dao.getMonthlyActivity(loggedInUser);

        JPanel charts = new JPanel(new GridLayout(1, 2, 30, 0));
        charts.setPreferredSize(new Dimension(800, 160));
        charts.setBackground(Color.WHITE);

        JPanel barChart = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int width = getWidth();
                int height = getHeight();

                g2.setColor(TEXT);
                g2.setFont(new Font("Arial", Font.BOLD, 13));
                g2.drawString("Deposits vs Withdrawals", 5, 18);

                double maxAmount = 1;

                for (Object[] row : monthlyData) {
                    maxAmount = Math.max(
                            maxAmount,
                            Math.max(
                                    ((BigDecimal) row[1]).doubleValue(),
                                    ((BigDecimal) row[2]).doubleValue()
                            )
                    );
                }

                int baseY = height - 25;
                int chartHeight = height - 60;
                int startX = 20;
                int gap = (width - 40) / 5;

                for (int i = 0; i < monthlyData.size(); i++) {

                    Object[] row = monthlyData.get(i);

                    double deposit =
                            ((BigDecimal) row[1]).doubleValue();

                    double withdrawal =
                            ((BigDecimal) row[2]).doubleValue();

                    int depositHeight =
                            (int) ((deposit / maxAmount) * chartHeight);

                    int withdrawalHeight =
                            (int) ((withdrawal / maxAmount) * chartHeight);

                    int x = startX + i * gap;

                    g2.setColor(BLUE);
                    g2.fillRoundRect(
                            x, baseY - depositHeight,
                            12, depositHeight, 5, 5
                    );

                    g2.setColor(new Color(90, 170, 220));
                    g2.fillRoundRect(
                            x + 15, baseY - withdrawalHeight,
                            12, withdrawalHeight, 5, 5
                    );

                    g2.setColor(Color.GRAY);
                    g2.setFont(new Font("Arial", Font.PLAIN, 10));
                    g2.drawString(row[0].toString(), x, baseY + 15);
                }
            }
        };

        JPanel lineChart = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int width = getWidth();
                int height = getHeight();

                g2.setColor(TEXT);
                g2.setFont(new Font("Arial", Font.BOLD, 13));
                g2.drawString("Transaction Activity", 5, 18);

                int maxActivity = 1;

                for (Object[] row : monthlyData) {
                    maxActivity = Math.max(
                            maxActivity,
                            (int) row[3]
                    );
                }

                int startX = 20;
                int baseY = height - 25;
                int chartHeight = height - 60;
                int gap = (width - 40) / 4;

                int[] points = new int[monthlyData.size()];

                for (int i = 0; i < monthlyData.size(); i++) {
                    points[i] = baseY -
                            ((int) monthlyData.get(i)[3] * chartHeight
                                    / maxActivity);
                }

                g2.setColor(BLUE);
                g2.setStroke(new BasicStroke(2));

                for (int i = 0; i < monthlyData.size() - 1; i++) {
                    g2.drawLine(
                            startX + i * gap,
                            points[i],
                            startX + (i + 1) * gap,
                            points[i + 1]
                    );
                }

                for (int i = 0; i < monthlyData.size(); i++) {

                    int x = startX + i * gap;
                    int y = points[i];

                    g2.fillOval(x - 4, y - 4, 8, 8);

                    g2.setColor(Color.GRAY);
                    g2.setFont(new Font("Arial", Font.PLAIN, 10));
                    g2.drawString(
                            monthlyData.get(i)[0].toString(),
                            x - 10,
                            baseY + 15
                    );

                    g2.setColor(BLUE);
                }
            }
        };

        barChart.setBackground(Color.WHITE);
        lineChart.setBackground(Color.WHITE);

        charts.add(barChart);
        charts.add(lineChart);

        panel.add(title, BorderLayout.NORTH);
        panel.add(charts, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTransactionsPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Recent Transactions");
        title.setFont(new Font("Arial", Font.BOLD, 17));
        title.setForeground(TEXT);

        String[] columns = {
            "Date", "Description", "Type", "Amount"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        TransactionHistoryDAO dao = new TransactionHistoryDAO();

        List<Object[]> transactions =
                dao.getTransactionHistory(loggedInUser);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd MMM yyyy, hh:mm a");

        int count = 0;

        for (Object[] transaction : transactions) {

            if (count >= 5) {
                break;
            }

            String type = transaction[0].toString();

            String description;

            switch (type) {
                case "DEPOSIT":
                    description = "Money Deposited";
                    break;

                case "WITHDRAW":
                    description = "Money Withdrawn";
                    break;

                case "TRANSFER_SENT":
                    description = "Money Sent";
                    break;

                case "TRANSFER_RECEIVED":
                    description = "Money Received";
                    break;

                default:
                    description = "Transaction";
            }

            String date = dateFormat.format(transaction[2]);
            String amount = "₹" + transaction[1];

            model.addRow(new Object[] {
                date,
                description,
                type,
                amount
            });

            count++;
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(table);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }
}
