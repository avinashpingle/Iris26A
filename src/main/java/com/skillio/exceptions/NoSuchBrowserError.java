package com.skillio.exceptions;

public class NoSuchBrowserError extends Error {
    private String browserName;
    public NoSuchBrowserError(String browserName) {
        this.browserName = browserName;
    }

    @Override
    public String getMessage() {
        return "Enter valid browser name: "+this.browserName;
    }
}
