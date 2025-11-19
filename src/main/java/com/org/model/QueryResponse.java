package com.org.model;

import java.util.List;

public class QueryResponse {
    private final String answer;
    private final List<String> sources;
    public QueryResponse(String answer, List<String> sources) {
        this.answer = answer; this.sources = sources;
    }
    public String getAnswer() { return answer; }
    public List<String> getSources() { return sources; }
}
