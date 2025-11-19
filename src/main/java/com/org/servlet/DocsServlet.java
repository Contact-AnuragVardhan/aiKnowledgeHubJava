package com.org.servlet;

import com.org.db.DBConnection;
import com.org.servlet.base.BaseServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import java.sql.*;
import org.json.JSONArray;


@WebServlet(name = "docsServlet", value = "/api/docs")
public class DocsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            resp.setStatus(401);
            resp.getWriter().write("{\"error\":\"unauthorized\"}");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        JSONArray docs = new JSONArray();

        String sql = "SELECT DISTINCT doc_name FROM document_chunks WHERE user_id = ? ORDER BY doc_name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                docs.put(rs.getString("doc_name"));
            }
        } catch (SQLException e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"db error\"}");
            e.printStackTrace();
            return;
        }

        resp.getWriter().write(docs.toString());
    }
}
