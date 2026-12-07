package com.example.splitdish;

import java.io.File;

/**
 * Attempts to parse a receipt using the primary parser.
 * If the primary parser is unavailable, uses the backup parser.
 */
public class FallbackReceiptParser implements ReceiptParser {

    private final ReceiptParser primaryParser;
    private final ReceiptParser backupParser;

    /**
     * Initializes the fallback parser with two parsing strategies.
     *
     * @param primaryParser The parser to attempt first.
     * @param backupParser The parser to use if the primary is unavailable.
     */
    public FallbackReceiptParser(ReceiptParser primaryParser,
                                 ReceiptParser backupParser) {

        this.primaryParser = primaryParser;
        this.backupParser = backupParser;
    }

    /**
     * Attempts to parse the receipt using the primary parser.
     *
     * @param image The selected receipt image.
     * @return The populated Receipt object.
     * @throws ReceiptParseException if parsing fails.
     */
    @Override
    public Receipt parseReceipt(File image)
            throws ReceiptParseException {

        try {

            // Attempt to parse the receipt using the primary parser.
            return primaryParser.parseReceipt(image);

        } catch (ParserUnavailableException e) {

            // The primary parser is unavailable.
            // Print a message so we know fallback occurred.
            System.out.println(e.getMessage());
            System.out.println("Switching to backup receipt parser.");

            // Attempt to parse the same image using the backup parser.
            return backupParser.parseReceipt(image);
        }
    }
}