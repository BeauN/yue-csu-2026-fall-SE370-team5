package com.example.splitdish;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Locale;
import java.time.Duration;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;

public class OpenAIReceiptParser implements ReceiptParser {

    private final String apiKey;

    private static final String MODEL = "gpt-4.1-mini";

    private static final String API_URL =
            "https://api.openai.com/v1/responses";


    /**
     * Creates an OpenAI receipt parser using the provided API key.
     *
     * @param apiKey The API key used to authenticate with OpenAI.
     */
    public OpenAIReceiptParser(String apiKey) {

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "API key cannot be empty."
            );
        }

        this.apiKey = apiKey;
    }


    /**
     * Sends a receipt image to OpenAI, extracts the structured
     * JSON response, and converts it into a Receipt object.
     *
     * @param image The receipt image selected by the user.
     * @return The populated Receipt object.
     * @throws ReceiptParseException if receipt parsing fails.
     */
    @Override
    public Receipt parseReceipt(File image)
            throws ReceiptParseException {

        try {

            // Validate the selected image.
            if (image == null || !image.exists()
                    || !image.isFile() || !image.canRead()) {

                throw new ReceiptParseException(
                        "Receipt image does not exist or cannot be read."
                );
            }


            // Determine the image format and MIME type.
            String fileName = image.getName().toLowerCase(Locale.ROOT);
            String mimeType;

            if (fileName.endsWith(".png")) {

                mimeType = "image/png";

            } else if (fileName.endsWith(".jpg")
                    || fileName.endsWith(".jpeg")) {

                mimeType = "image/jpeg";

            } else {

                throw new ReceiptParseException(
                        "Unsupported image format. Use JPG, JPEG, or PNG."
                );
            }


            // Read the image file and encode it as Base64.
            byte[] imageBytes = Files.readAllBytes(image.toPath());

            String base64Image =
                    Base64.getEncoder().encodeToString(imageBytes);

            // OpenAI accepts the encoded image as a data URL.
            String imageDataURL =
                    "data:" + mimeType + ";base64," + base64Image;


            // Build the OpenAI request body.
            JsonObject requestBody = new JsonObject();

            requestBody.addProperty("model", MODEL);


            // Create the input array and user message.
            JsonArray input = new JsonArray();
            JsonObject message = new JsonObject();

            message.addProperty("role", "user");


            // Add instructions explaining what information
            // OpenAI should extract from the receipt.
            JsonArray content = new JsonArray();
            JsonObject textPart = new JsonObject();

            textPart.addProperty("type", "input_text");

            textPart.addProperty(
                    "text",
                    "Extract the restaurant name, purchased items, " +
                            "quantities, line totals, subtotal, tax, and total " +
                            "from this receipt. Copy monetary values directly " +
                            "from the receipt. Do not calculate unit prices, " +
                            "divide line totals, or invent missing values. " +
                            "Return the receipt information as structured JSON."
            );

            content.add(textPart);


            // Attach the encoded receipt image.
            JsonObject imagePart = new JsonObject();

            imagePart.addProperty("type", "input_image");
            imagePart.addProperty("image_url", imageDataURL);
            imagePart.addProperty("detail", "high");

            content.add(imagePart);

            message.add("content", content);

            input.add(message);

            requestBody.add("input", input);


            // Request structured JSON output using our receipt schema.
            JsonObject textConfig = new JsonObject();

            JsonObject format = new JsonObject();

            format.addProperty("type", "json_schema");
            format.addProperty("name", "receipt");
            format.addProperty("strict", true);

            format.add("schema", createReceiptSchema());

            textConfig.add("format", format);

            requestBody.add("text", textConfig);


            // Construct the HTTP request.
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(
                            requestBody.toString()
                    ))
                    .build();


            // Create an HTTP client and send the request.
            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );


            // Check whether OpenAI returned a successful response.
            if (response.statusCode() != 200) {

                // Print the API response for debugging.
                System.err.println(response.body());

                throw new ReceiptParseException(
                        "OpenAI API error: " + response.statusCode()
                );
            }


            // Convert the API response into a JSON object.
            JsonObject responseJson = JsonParser
                    .parseString(response.body())
                    .getAsJsonObject();


            // Verify that OpenAI completed the request.
            if (responseJson.has("status")
                    && !"completed".equals(
                    responseJson.get("status").getAsString()
            )) {

                throw new ReceiptParseException(
                        "OpenAI response was not completed."
                );
            }


            // Retrieve the output array from the response.
            JsonArray output = responseJson.getAsJsonArray("output");

            if (output == null) {

                throw new ReceiptParseException(
                        "OpenAI did not return receipt data."
                );
            }


            // Accumulate the structured JSON text returned by OpenAI.
            StringBuilder extractedText = new StringBuilder();


            // Examine each object in the output array.
            for (JsonElement outputElement : output) {

                JsonObject outputObject =
                        outputElement.getAsJsonObject();


                // Skip output objects that are not messages.
                if (!outputObject.has("type")
                        || !"message".equals(
                        outputObject.get("type").getAsString()
                )) {

                    continue;
                }


                // Skip messages that do not contain content.
                if (!outputObject.has("content")) {
                    continue;
                }


                JsonArray outputContent =
                        outputObject.getAsJsonArray("content");


                // Examine each content object in the message.
                for (JsonElement contentElement : outputContent) {

                    JsonObject contentObject =
                            contentElement.getAsJsonObject();


                    // Extract the JSON text returned by OpenAI.
                    if (contentObject.has("type")
                            && "output_text".equals(
                            contentObject.get("type").getAsString()
                    )) {

                        extractedText.append(
                                contentObject.get("text").getAsString()
                        );
                    }


                    // Handle situations where OpenAI refuses
                    // to process the receipt.
                    if (contentObject.has("type")
                            && "refusal".equals(
                            contentObject.get("type").getAsString()
                    )) {

                        throw new ReceiptParseException(
                                "OpenAI refused to process the receipt."
                        );
                    }
                }
            }


            // Make sure readable receipt data was returned.
            if (extractedText.length() == 0) {

                throw new ReceiptParseException(
                        "OpenAI returned no readable receipt data."
                );
            }


            // Convert the extracted text into a JSON object.
            JsonObject receiptData = JsonParser
                    .parseString(extractedText.toString())
                    .getAsJsonObject();


            // Convert the JSON data into a Receipt object.
            return convertToReceipt(receiptData);


        } catch (ReceiptParseException e) {

            // Allow existing receipt parsing exceptions to propagate.
            throw e;

        } catch (IOException | InterruptedException e) {

            // Print the underlying exception for debugging.
            e.printStackTrace();

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            throw new ReceiptParseException(
                    "Unable to communicate with OpenAI or read receipt image.",
                    e
            );

        } catch (Exception e) {

            throw new ReceiptParseException(
                    "Unable to parse OpenAI receipt information: "
                            + e.getMessage(),
                    e
            );
        }
    }


    /**
     * Creates the structured JSON schema that OpenAI must follow.
     *
     * @return The receipt JSON schema.
     */
    private JsonObject createReceiptSchema() {

        JsonObject schema = new JsonObject();

        schema.addProperty("type", "object");

        // Prevent OpenAI from returning properties
        // that are not defined in our schema.
        schema.addProperty("additionalProperties", false);

        JsonObject properties = new JsonObject();


        // Define the restaurant name property.
        properties.add(
                "restaurantName",
                createStringSchema()
        );


        // Define the array containing the receipt items.
        JsonObject itemsSchema = new JsonObject();

        itemsSchema.addProperty("type", "array");


        // Define the structure of each individual receipt item.
        JsonObject itemSchema = new JsonObject();

        itemSchema.addProperty("type", "object");

        // Strict structured output requires this setting
        // for nested objects as well.
        itemSchema.addProperty("additionalProperties", false);

        JsonObject itemProperties = new JsonObject();


        // Define the item name.
        itemProperties.add(
                "name",
                createStringSchema()
        );


        // Define the item quantity.
        JsonObject quantitySchema = new JsonObject();

        quantitySchema.addProperty("type", "integer");

        itemProperties.add("quantity", quantitySchema);


        // Define the total price of the receipt line.
        JsonObject lineTotalSchema = new JsonObject();

        lineTotalSchema.addProperty("type", "number");

        itemProperties.add("lineTotal", lineTotalSchema);


        itemSchema.add("properties", itemProperties);


        // Specify the required properties for each item.
        JsonArray itemRequired = new JsonArray();

        itemRequired.add("name");
        itemRequired.add("quantity");
        itemRequired.add("lineTotal");

        itemSchema.add("required", itemRequired);


        // Associate the individual item schema with the items array.
        itemsSchema.add("items", itemSchema);

        properties.add("items", itemsSchema);


        // Define the monetary values on the receipt.
        JsonObject numberSchema = new JsonObject();

        numberSchema.addProperty("type", "number");

        properties.add("subtotal", numberSchema);
        properties.add("tax", numberSchema);
        properties.add("total", numberSchema);


        schema.add("properties", properties);


        // Specify the required properties for the entire receipt.
        JsonArray required = new JsonArray();

        required.add("restaurantName");
        required.add("items");
        required.add("subtotal");
        required.add("tax");
        required.add("total");

        schema.add("required", required);


        return schema;
    }


    /**
     * Creates a JSON schema representing a string property.
     *
     * @return A string JSON schema.
     */
    private JsonObject createStringSchema() {

        JsonObject schema = new JsonObject();

        schema.addProperty("type", "string");

        return schema;
    }


    /**
     * Converts OpenAI's structured JSON response into
     * SplitDish Receipt and ReceiptItem objects.
     *
     * @param data The extracted receipt JSON.
     * @return The populated Receipt object.
     * @throws ReceiptParseException if the receipt data is invalid.
     */
    private Receipt convertToReceipt(JsonObject data)
            throws ReceiptParseException {

        try {

            // Verify that the restaurant name exists.
            if (!data.has("restaurantName")
                    || data.get("restaurantName").isJsonNull()) {

                throw new ReceiptParseException(
                        "Receipt is missing its restaurant name."
                );
            }


            // Extract the restaurant name.
            String restaurantName =
                    data.get("restaurantName").getAsString();


            // Make sure the restaurant name is not empty.
            if (restaurantName.trim().isEmpty()) {

                throw new ReceiptParseException(
                        "Receipt restaurant name is empty."
                );
            }


            // Verify that all required receipt totals exist.
            if (!data.has("subtotal")
                    || !data.has("tax")
                    || !data.has("total")
                    || data.get("subtotal").isJsonNull()
                    || data.get("tax").isJsonNull()
                    || data.get("total").isJsonNull()) {

                throw new ReceiptParseException(
                        "Receipt is missing subtotal, tax, or total."
                );
            }


            // Extract the monetary values reported on the receipt.
            double reportedSubtotal =
                    data.get("subtotal").getAsDouble();

            double tax =
                    data.get("tax").getAsDouble();

            double total =
                    data.get("total").getAsDouble();


            // Reject negative, infinite, or invalid monetary values.
            if (!Double.isFinite(reportedSubtotal)
                    || !Double.isFinite(tax)
                    || !Double.isFinite(total)
                    || reportedSubtotal < 0
                    || tax < 0
                    || total < 0) {

                throw new ReceiptParseException(
                        "Receipt contains invalid monetary values."
                );
            }


            // Create the Receipt object.
            Receipt receipt = new Receipt(restaurantName);


            // Retrieve the array of purchased items.
            JsonArray items = data.getAsJsonArray("items");

            if (items == null) {

                throw new ReceiptParseException(
                        "Receipt does not contain an items list."
                );
            }


            // Process each receipt line.
            for (JsonElement element : items) {

                JsonObject itemData = element.getAsJsonObject();


                // Verify that the item contains all required properties.
                if (!itemData.has("name")
                        || !itemData.has("quantity")
                        || !itemData.has("lineTotal")
                        || itemData.get("name").isJsonNull()
                        || itemData.get("quantity").isJsonNull()
                        || itemData.get("lineTotal").isJsonNull()) {

                    throw new ReceiptParseException(
                            "Receipt contains an incomplete item."
                    );
                }


                // Extract the item name, quantity, and line total.
                String name =
                        itemData.get("name").getAsString();

                int quantity =
                        itemData.get("quantity").getAsInt();

                double lineTotal =
                        itemData.get("lineTotal").getAsDouble();


                // Validate the extracted item values.
                if (name.trim().isEmpty()
                        || quantity <= 0
                        || !Double.isFinite(lineTotal)
                        || lineTotal < 0) {

                    throw new ReceiptParseException(
                            "Invalid item quantity or price: " + name
                    );
                }


                // Calculate the price of one individual item.
                double unitPrice = lineTotal / quantity;


                // Create a separate ReceiptItem for each purchased unit.
                for (int i = 0; i < quantity; i++) {

                    ReceiptItem item =
                            new ReceiptItem(name, unitPrice);

                    receipt.addItem(item);
                }
            }


            // Store the extracted tax.
            // The Receipt automatically recalculates its total.
            receipt.setTax(tax);


            // Preserve the original reported total so the controller
            // can detect discrepancies between the original receipt
            // and the calculated receipt total.
            receipt.setReportedTotal(total);


            // Return the completed Receipt.
            return receipt;


        } catch (ReceiptParseException e) {

            throw e;

        } catch (Exception e) {

            throw new ReceiptParseException(
                    "Unable to convert OpenAI response into a Receipt.",
                    e
            );
        }
    }
}