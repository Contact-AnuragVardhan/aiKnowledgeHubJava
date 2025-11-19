package com.org.service;

import com.org.db.DBConnection;
import java.sql.*;
import java.util.*;
import com.org.model.DocumentChunk;
import org.postgresql.util.PGobject;

public class VectorStore {
    public void insertChunk(int userId, String docName, int index, String content, double[] embedding) {
        String sql = "INSERT INTO document_chunks (user_id, doc_name, chunk_index, content, embedding) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int colIndex = 1;
            ps.setInt(colIndex++, userId);
            ps.setString(colIndex++, docName);
            ps.setInt(colIndex++, index);
            ps.setString(colIndex++, sanitizeText(content));

            // Convert Java double[] to PostgreSQL vector string literal
            StringBuilder vecStr = new StringBuilder("[");
            for (int i = 0; i < embedding.length; i++) {
                vecStr.append(embedding[i]);
                if (i < embedding.length - 1) vecStr.append(",");
            }
            vecStr.append("]");

            // Use PGobject to tell JDBC this is a 'vector' type
            PGobject vectorObject = new PGobject();
            vectorObject.setType("vector");
            vectorObject.setValue(vecStr.toString());

            ps.setObject(colIndex++, vectorObject);
            ps.executeUpdate();

            System.out.println("Inserted chunk " + index + " for document " + docName);

        } catch (SQLException e) {
            System.err.println("Error inserting chunk: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<DocumentChunk> searchTopK(int userId, double[] qVec, int k, String docName) {
        List<DocumentChunk> list = new ArrayList<>();

        // Convert query vector to PostgreSQL format
        StringBuilder qVecStr = new StringBuilder("[");
        for (int i = 0; i < qVec.length; i++) {
            qVecStr.append(qVec[i]);
            if (i < qVec.length - 1) qVecStr.append(",");
        }
        qVecStr.append("]");

        String sql = "SELECT doc_name, content, embedding <#> ?::vector AS distance " +
                "FROM document_chunks WHERE user_id = ? AND ( ? IS NULL OR doc_name = ? ) " +
                "ORDER BY distance ASC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int colIndex = 1;
            ps.setString(colIndex++, qVecStr.toString());
            ps.setInt(colIndex++, userId);
            ps.setString(colIndex++, docName);
            ps.setString(colIndex++, docName);
            ps.setInt(colIndex++, k);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new DocumentChunk(
                        rs.getString("doc_name"),
                        rs.getString("content"),
                        rs.getDouble("distance")
                ));
            }

            System.out.println("Retrieved " + list.size() + " similar chunks.");

        } catch (SQLException e) {
            System.err.println("Error during vector search: " + e.getMessage());
        }

        return list;
    }

    private String sanitizeText(String text) {
        if (text == null) return "";
        return text
                .replaceAll("\u0000", "")
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", " ")
                .trim();
    }
}
