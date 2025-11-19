package com.org.servlet;

import com.org.servlet.base.BaseServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import java.io.*;
import com.org.service.EmbeddingService;
import com.org.service.VectorStore;
import org.json.JSONObject;

@WebServlet(name = "ingestServlet", value = "/api/ingest")
@MultipartConfig
public class IngestServlet extends BaseServlet {
    private final String BASE_PATH = "D:\\Project\\aiKnowledgeHub\\docs";
    private final EmbeddingService embedder = new EmbeddingService();
    private final VectorStore store = new VectorStore();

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
        Part filePart = req.getPart("file");

        if (filePart == null) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"file missing\"}");
            return;
        }

        // Save locally
        String fileName = filePart.getSubmittedFileName();
        File file = new File(BASE_PATH, fileName);
        try (InputStream in = filePart.getInputStream();
             OutputStream out = new FileOutputStream(file)) {
            in.transferTo(out);
        }

        String text = embedder.extractText(file);
        embedder.chunkAndStore(userId, fileName, text, store);

        JSONObject json = new JSONObject();
        json.put("name", fileName);
        json.put("status", "Indexed into pgvector");
        resp.getWriter().write(json.toString());
    }

}
