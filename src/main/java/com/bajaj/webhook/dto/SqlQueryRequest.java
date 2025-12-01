package com.bajaj.webhook.dto;

public class SqlQueryRequest {
    private String finalQuery;
    
    public SqlQueryRequest() {}
    
    public SqlQueryRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }
    
    public String getFinalQuery() {
        return finalQuery;
    }
    
    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}
