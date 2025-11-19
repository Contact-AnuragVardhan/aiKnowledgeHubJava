package com.org.db;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;


public class DBConnectionTest {
    @Test
    @DisplayName("Verify connection to Supabase PostgreSQL database")
    void testDatabaseConnection() {
        try (Connection connection = DBConnection.getConnection()) {
            assertNotNull(connection, "Connection should not be null");
            assertFalse(connection.isClosed(), "Connection should be open");
            System.out.println("Connected successfully to Supabase PostgreSQL!");
        } catch (SQLException e) {
            fail("Database connection failed: " + e.getMessage());
        }
    }
}
