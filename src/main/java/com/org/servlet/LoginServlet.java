package com.org.servlet;

import com.org.servlet.base.BaseServlet;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import org.json.JSONObject;
import com.org.db.DBConnection;
import java.security.MessageDigest;

@WebServlet(name = "loginServlet", value = "/api/login")
public class LoginServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        JSONObject body = new JSONObject(req.getReader().lines().reduce("", (a,b)->a+b));
        String username = body.optString("username");
        String password = body.optString("password");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, password_hash FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getString("password_hash").equals(hash(password))) {
                HttpSession session = req.getSession(true);
                session.setAttribute("userId", rs.getInt("id"));
                resp.getWriter().write("{\"status\":\"ok\"}");
            } else {
                resp.setStatus(401);
                resp.getWriter().write("{\"error\":\"invalid credentials\"}");
            }
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"server error\"}");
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
