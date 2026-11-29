package com.example.splitdish;

/**
 * Indicates that a receipt parser is temporarily unavailable
 * due to rate limits, quota restrictions, or high demand.
 */
public class ParserUnavailableException extends ReceiptParseException {

    public ParserUnavailableException(String message) {
        super(message);
    }
}