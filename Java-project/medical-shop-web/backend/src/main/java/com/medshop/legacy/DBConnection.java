package com.medshop.legacy;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/medical_shop?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root",
                "3524"   // put your MySQL password or "" if none
            );

        } catch (Exception e) {
            System.out.println(" DB Connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}