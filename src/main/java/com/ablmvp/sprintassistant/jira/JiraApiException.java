package com.ablmvp.sprintassistant.jira;

public class JiraApiException extends RuntimeException {
    private final Integer statusCode;

    public JiraApiException(String message) {
        this(message, null, null);
    }

    public JiraApiException(String message, Throwable cause) {
        this(message, null, cause);
    }

    public JiraApiException(String message, Integer statusCode) {
        this(message, statusCode, null);
    }

    public JiraApiException(String message, Integer statusCode, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public Integer statusCode() {
        return statusCode;
    }
}
