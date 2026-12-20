package com.example.xmlpayload;

import java.util.List;

/**
 * Runtime exception thrown when XML validation fails.
 */
public class XmlValidationException extends RuntimeException {
    private final List<String> errors;

    public XmlValidationException(String message, List<String> errors) {
        super(message);
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
