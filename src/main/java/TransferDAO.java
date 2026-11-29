
package com.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransferDAO {

    public boolean transferMoney(String sender, String receiver,
                                 BigDecimal amount) {

        if (sender == null || receiver == null || amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0
                || sender.equalsIgnoreCase(receiver)
                || amount.scale() > 2) {
            return false;
        }

        String debitSql =
                "UPDATE users SET balance = balance - ? " +
                "WHERE username = ? AND balance >= ?";

        String creditSql =
                "UPDATE users SET balance = balance + ? WHERE username = ?";

        String senderHistory =
                "INSERT INTO transactions (user_id, transaction_type, amount) " +
                "SELECT user_id, 'TRANSFER_SENT', ? FROM users WHERE username = ?";

        String receiverHistory =
                "INSERT INTO transactions (user_id, transaction_type, amount) " +
                "SELECT user_id, 'TRANSFER_RECEIVED', ? FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int debited;

                try (PreparedStatement ps = con.prepareStatement(debitSql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setString(2, sender);
                    ps.setBigDecimal(3, amount);
                    debited = ps.executeUpdate();
                }

                if (debited != 1) {
                    con.rollback();
                    return false;
                }

                int credited;

                try (PreparedStatement ps = con.prepareStatement(creditSql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setString(2, receiver);
                    credited = ps.executeUpdate();
                }

                if (credited != 1) {
                    con.rollback();
                    return false;
                }

                try (PreparedStatement ps = con.prepareStatement(senderHistory)) {
                    ps.setBigDecimal(1, amount);
                    ps.setString(2, sender);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(receiverHistory)) {
                    ps.setBigDecimal(1, amount);
                    ps.setString(2, receiver);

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
