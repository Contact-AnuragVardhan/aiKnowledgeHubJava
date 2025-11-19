package com.org.service;

import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;
import com.org.model.*;

public class RagService {
    private final VectorStore store;
    private final EmbeddingService embedder = new EmbeddingService();
    private static final String OPENAI_KEY = System.getenv("OPENAI_API_KEY");

    public RagService(VectorStore store) {
        this.store = store;
    }

    public QueryResponse answerQuery(int userId, String docName, String query) throws IOException {
        double[] qVec = embedder.embedText(query);
        List<DocumentChunk> top = store.searchTopK(userId, qVec, 5, docName);

        StringBuilder context = new StringBuilder();
        for (DocumentChunk c : top) {
            context.append(c.getText()).append("\n");
        }

        String prompt = "You are an assistant that answers using only the given context.\\nContext:\\n"
                + context + "\\nQuestion: " + query + "\\nAnswer:";

        String answer = callLLM(prompt);
        List<String> srcs = top.stream().map(DocumentChunk::getDocName).toList();
        return new QueryResponse(answer, srcs);
    }

    private String callLLM(String prompt) throws IOException {
        URL url = new URL("https://api.openai.com/v1/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + OPENAI_KEY);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        JSONObject payload = new JSONObject();
        payload.put("model", "gpt-4o-mini");
        JSONArray msgs = new JSONArray().put(new JSONObject()
                .put("role", "user").put("content", prompt));
        payload.put("messages", msgs);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(payload.toString().getBytes());
        }

        JSONObject resp = new JSONObject(new String(conn.getInputStream().readAllBytes()));
        return resp.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
    }
}
