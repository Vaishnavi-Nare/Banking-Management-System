package com.bank;

import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        try {
            Connection con = DatabaseConnection.getConnection();

            if (con != null) {
                System.out.println("MySQL Connected Successfully!");
            }

            con.close();

        } catch (Exception e) {
            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}