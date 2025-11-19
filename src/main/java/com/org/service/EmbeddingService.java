package com.org.service;

import java.io.*;
import java.net.*;
import java.util.*;

import org.json.*;

import java.nio.file.Files;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class EmbeddingService {
    private static final String OPENAI_KEY = System.getenv("OPENAI_API_KEY");
    private static final String EMBED_URL = "https://api.openai.com/v1/embeddings";

    public String extractText(File file) throws IOException {
        String name = file.getName().toLowerCase();

        if (name.endsWith(".docx")) {
            try (FileInputStream fis = new FileInputStream(file);
                 XWPFDocument doc = new XWPFDocument(fis);
                 XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                return extractor.getText();
            }
        } else if (name.endsWith(".txt") || name.endsWith(".md")) {
            return Files.readString(file.toPath());
        } else if (name.endsWith(".pdf")) {
            try (PDDocument pdf = Loader.loadPDF(file)) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(pdf);
            }
        } else {
            return Files.readString(file.toPath());
        }
    }

    public void chunkAndStore(int userId, String docName, String text, VectorStore store) throws IOException {
        if (text.length() > 100_000) {
            text = text.substring(0, 100_000);
            System.out.println("Document too large, truncated to 100k characters for embedding as this is a POC now");
        }
        List<String> chunks = new ArrayList<>();
        // roughly ~1500–2000 tokens
        int chunkSize = 3000;
        for (int start = 0; start < text.length(); start += chunkSize) {
            int end = Math.min(text.length(), start + chunkSize);
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
        }
        System.out.println("Created " + chunks.size() + " chunks for document: " + docName);
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            System.out.println("Embedding chunk " + (i + 1) + "/" + chunks.size() + " (length=" + chunk.length() + ")");
            try {
                double[] vector = embedText(chunk);
                store.insertChunk(userId, docName, i, chunk, vector);
            } catch (IOException e) {
                System.err.println("Failed to embed chunk " + (i + 1) + ": " + e.getMessage());
            }

            // small delay to avoid API rate limits
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {}
        }
        System.out.println("All chunks for " + docName + " embedded and stored successfully.");
    }

    public double[] embedText(String content) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(EMBED_URL).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + OPENAI_KEY);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("User-Agent", "AIKnowledgeHub/1.0");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        conn.setDoOutput(true);

        JSONObject payload = new JSONObject();
        //ALTER TABLE document_chunks ALTER COLUMN embedding TYPE vector(3072);
        // if we change model text-embedding-3-small (1536 dims) to
        //text-embedding-3-large (3072 dims)
        payload.put("model", "text-embedding-3-small");
        payload.put("input", content);
        payload.put("encoding_format", "float");

        try (OutputStream os = conn.getOutputStream()) {
            os.write(payload.toString().getBytes());
        }

        int status = conn.getResponseCode();
        InputStream is = (status == 200) ? conn.getInputStream() : conn.getErrorStream();
        String response = new String(is.readAllBytes());

        if (status != 200) {
            throw new IOException("OpenAI API error (" + status + "): " + response);
        }

        JSONObject resp = new JSONObject(response);
        JSONArray arr = resp.getJSONArray("data")
                .getJSONObject(0)
                .getJSONArray("embedding");

        double[] vec = new double[arr.length()];
        for (int i = 0; i < arr.length(); i++) vec[i] = arr.getDouble(i);
        return vec;
    }
}
