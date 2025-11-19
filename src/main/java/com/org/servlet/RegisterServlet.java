package com.org.servlet;

import com.org.servlet.base.BaseServlet;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import org.json.JSONObject;
import com.org.db.DBConnection;
import java.security.MessageDigest;

@WebServlet(name = "registerServlet", value = "/api/register")
public class RegisterServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        JSONObject body = new JSONObject(req.getReader().lines().reduce("", (a, b) -> a + b));

        String username = body.optString("username");
        String password = body.optString("password");

        if (username.isEmpty() || password.isEmpty()) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"missing fields\"}");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password_hash) VALUES (?, ?)");
            ps.setString(1, username);
            ps.setString(2, hash(password));
            ps.executeUpdate();
            resp.getWriter().write("{\"status\":\"registered\"}");
        } catch (SQLException e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"user exists\"}");
        }
    }

    private String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
