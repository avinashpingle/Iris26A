package com.skillio.exceptions;

public class NoSuchLocatorException extends RuntimeException {

    private String locatorName;
    public NoSuchLocatorException(String locatorName) {
        this.locatorName = locatorName;
    }

    @Override
    public String getMessage() {
        return "Invalid locator type: "+locatorName;
    }
}
