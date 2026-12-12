package com.agencevoyage.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://localhost:3306/agence_voyage_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";           // ← Change si ton user MySQL est différent
    private static final String PASSWORD = "";           // ← Mets ton mot de passe MySQL ici !

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}