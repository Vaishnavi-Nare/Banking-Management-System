
package com.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class TransactionDAO {

    public boolean depositMoney(String username, BigDecimal amount) {
        String updateSql =
                "UPDATE users SET balance = balance + ? WHERE username = ?";

        String insertSql =
                "INSERT INTO transactions (user_id, transaction_type, amount) " +
                "SELECT user_id, 'DEPOSIT', ? FROM users WHERE username = ?";

        return executeTransaction(username, amount, updateSql, insertSql, false);
    }

    public boolean withdrawMoney(String username, BigDecimal amount) {
        String updateSql =
                "UPDATE users SET balance = balance - ? " +
                "WHERE username = ? AND balance >= ?";

        String insertSql =
                "INSERT INTO transactions (user_id, transaction_type, amount) " +
                "SELECT user_id, 'WITHDRAW', ? FROM users WHERE username = ?";

        return executeTransaction(username, amount, updateSql, insertSql, true);
    }

    private boolean executeTransaction(
            String username,
            BigDecimal amount,
            String updateSql,
            String insertSql,
            boolean withdrawal) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int updated;

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setString(2, username);

                    if (withdrawal) {
                        ps.setBigDecimal(3, amount);
                    }

                    updated = ps.executeUpdate();
                }

                if (updated != 1) {
                    con.rollback();
                    return false;
                }

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setString(2, username);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
