package com.example.splitdish;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;
import java.io.File;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.io.IOException;

public class ReceiptSourceController {
    private File selectedFile;
    private ReceiptParser receiptParser;
    @FXML
    private ImageView receiptImageView;

    @FXML
    private Button continueButton;


    /**
     * Initializes the primary and backup receipt parsers
     * using API keys stored in environment variables.
     */
    @FXML
    private void initialize() {

        // Retrieve both API keys from the environment.
        String geminiApiKey = System.getenv("GEMINI_API_KEY");
        String openAIApiKey = System.getenv("OPENAI_API_KEY");

        // Verify that the Gemini API key has been configured.
        if (geminiApiKey == null || geminiApiKey.trim().isEmpty()) {
            AlertUtils.showError("Missing API Key",
                    "The Gemini API key has not been configured.");
            return;
        }

        // Verify that the OpenAI API key has been configured.
        if (openAIApiKey == null || openAIApiKey.trim().isEmpty()) {
            AlertUtils.showError("Missing API Key",
                    "The OpenAI API key has not been configured.");
            return;
        }

        // Create Gemini as our primary parser.
        ReceiptParser primaryParser =
                new GeminiReceiptParser(geminiApiKey);

        // Create OpenAI as our backup parser.
        ReceiptParser backupParser =
                new OpenAIReceiptParser(openAIApiKey);

        // Create the fallback parser using both parsing strategies.
        receiptParser = new FallbackReceiptParser(
                primaryParser, backupParser);
    }

    @FXML
    protected void onUploadClick() {
        FileChooser fileChooser = new FileChooser();

        //restricting the file extension types
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Image Files",
                "*.png", "*.jpg", "*.jpeg"
            )
        );

        Stage stage = (Stage) receiptImageView.getScene().getWindow();
        selectedFile = fileChooser.showOpenDialog(stage);

        if(selectedFile != null) {
            System.out.println(selectedFile.getAbsolutePath());

            //converting the file to something setImage understands
            Image image = new Image(selectedFile.toURI().toString());
            //setting the image
            receiptImageView.setImage(image);

            //allow the user to continue if the image selected is correct
            continueButton.setDisable(false);
        }
    }

    @FXML
    protected void onContinueClick() {

        // Make sure the user has selected a receipt image.
        if (selectedFile == null) {
            return;
        }

        // Make sure the receipt parser was initialized successfully.
        if (receiptParser == null) {
            AlertUtils.showError("Parser Unavailable",
                    "The receipt parser has not been initialized.");
            return;
        }

        try {
            // Send the selected image to the parser.
            // The parser creates and returns a populated Receipt.
            Receipt receipt = receiptParser.parseReceipt(selectedFile);

            // Retrieve the original total extracted from the receipt.
            Double reportedTotal = receipt.getReportedTotal();

            // Check whether the parser provided a reported total.
            if (reportedTotal != null) {

                // Retrieve the total calculated from the items and tax.
                double calculatedTotal = receipt.getTotal();

                // Compare both totals in whole cents to avoid
                // floating-point comparison errors.
                if (Math.round(reportedTotal * 100.0) !=
                        Math.round(calculatedTotal * 100.0)) {

                    AlertUtils.showWarning("Receipt Total Mismatch",
                            String.format(
                                    "Reported total: $%.2f\n"
                                            + "Calculated total: $%.2f\n\n"
                                            + "Please review the receipt items and tax.",
                                    reportedTotal, calculatedTotal));
                }
            }

            // Create a Bill containing the parsed Receipt.
            Bill bill = new Bill(receipt);


            // Load the Receipt Review screen.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("receipt-review-view.fxml"));

            Scene scene = new Scene(loader.load(), 390, 700);

            // Retrieve the controller for the new screen.
            ReceiptReviewController controller = loader.getController();

            // Pass the newly created Bill to Receipt Review.
            controller.setBill(bill);

            // Display the Receipt Review screen.
            Stage stage = (Stage) continueButton.getScene().getWindow();
            stage.setScene(scene);

        } catch (ReceiptParseException e) {

            // Handle errors that occur while parsing the receipt.
            AlertUtils.showError("Receipt Parsing Error", e.getMessage());

        } catch (IOException e) {

            // Handle errors that occur while loading the next screen.
            e.printStackTrace();
            AlertUtils.showError("Navigation Error",
                    "Unable to open the Receipt Review screen.");
        }
    }

}
