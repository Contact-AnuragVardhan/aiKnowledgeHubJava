package com.org.model;

public class DocumentChunk {
    private final String docName;
    private final String text;
    private final double distance;

    public DocumentChunk(String docName, String text, double distance) {
        this.docName = docName; this.text = text; this.distance = distance;
    }
    public String getDocName() { return docName; }
    public String getText() { return text; }
    public double getDistance() { return distance; }
}
