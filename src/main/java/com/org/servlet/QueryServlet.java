package com.org.servlet;

import com.org.servlet.base.BaseServlet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.*;
import org.json.*;
import com.org.model.QueryResponse;
import com.org.service.RagService;
import com.org.service.VectorStore;

@WebServlet(name = "queryServlet", value = "/api/query")
public class QueryServlet extends BaseServlet {
    private final VectorStore store = new VectorStore();
    private final RagService rag = new RagService(store);

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.setStatus(401);
            resp.getWriter().write("{\"error\":\"unauthorized\"}");
            return;
        }
        int userId = (int) session.getAttribute("userId");
        resp.setContentType("application/json");
        String body = req.getReader().lines().reduce("", (a, b) -> a + b);
        JSONObject jsonReq = new JSONObject(body);
        String docName = jsonReq.optString("docName", null);

        String query = jsonReq.optString("query", "");
        if (query.isEmpty()) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"query missing\"}");
            return;
        }

        QueryResponse result = rag.answerQuery(userId, docName, query);

        JSONObject json = new JSONObject();
        json.put("answer", result.getAnswer());
        json.put("sources", result.getSources());
        resp.getWriter().write(json.toString());
    }

}
