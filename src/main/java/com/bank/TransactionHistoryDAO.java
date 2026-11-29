
package com.bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class TransactionHistoryDAO {

    public List<Object[]> getTransactionHistory(String username) {

        List<Object[]> history = new ArrayList<>();

        String sql = "SELECT t.transaction_type, t.amount, t.transaction_date " +
                     "FROM transactions t " +
                     "JOIN users u ON t.user_id = u.user_id " +
                     "WHERE u.username = ? " +
                     "ORDER BY t.transaction_date DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("transaction_type"),
                    rs.getBigDecimal("amount"),
                    rs.getTimestamp("transaction_date")
                };

                history.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return history;
    }

    public BigDecimal getTotalDeposits(String username) {
        return getTotalAmount(username, "DEPOSIT");
    }

    public BigDecimal getTotalWithdrawals(String username) {
        return getTotalAmount(username, "WITHDRAW");
    }

    private BigDecimal getTotalAmount(String username, String type) {

        String sql = "SELECT COALESCE(SUM(t.amount), 0) AS total " +
                     "FROM transactions t " +
                     "JOIN users u ON t.user_id = u.user_id " +
                     "WHERE u.username = ? AND t.transaction_type = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, type);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getBigDecimal("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    public List<Object[]> getMonthlyActivity(String username) {

        List<Object[]> activity = new ArrayList<>();

        YearMonth currentMonth = YearMonth.now();
        YearMonth startMonth = currentMonth.minusMonths(4);

        String sql =
                "SELECT DATE_FORMAT(t.transaction_date, '%Y-%m') AS month_key, " +
                "SUM(CASE WHEN t.transaction_type = 'DEPOSIT' THEN t.amount ELSE 0 END) AS deposits, " +
                "SUM(CASE WHEN t.transaction_type = 'WITHDRAW' THEN t.amount ELSE 0 END) AS withdrawals, " +
                "COUNT(*) AS total_transactions " +
                "FROM transactions t " +
                "JOIN users u ON t.user_id = u.user_id " +
                "WHERE u.username = ? AND t.transaction_date >= ? " +
                "GROUP BY DATE_FORMAT(t.transaction_date, '%Y-%m')";

        Map<String, Object[]> monthlyData = new HashMap<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setDate(2, java.sql.Date.valueOf(
                    startMonth.atDay(1)));

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                String monthKey = rs.getString("month_key");

                Object[] values = {
                    rs.getBigDecimal("deposits"),
                    rs.getBigDecimal("withdrawals"),
                    rs.getInt("total_transactions")
                };

                monthlyData.put(monthKey, values);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM");

        for (int i = 0; i < 5; i++) {

            YearMonth month = startMonth.plusMonths(i);

            Object[] values = monthlyData.get(
                    month.format(DateTimeFormatter.ofPattern("yyyy-MM")));

            BigDecimal deposits = BigDecimal.ZERO;
            BigDecimal withdrawals = BigDecimal.ZERO;
            int totalTransactions = 0;

            if (values != null) {
                deposits = (BigDecimal) values[0];
                withdrawals = (BigDecimal) values[1];
                totalTransactions = (int) values[2];
            }

            activity.add(new Object[] {
                month.format(formatter),
                deposits,
                withdrawals,
                totalTransactions
            });
        }

        return activity;
    }
}
