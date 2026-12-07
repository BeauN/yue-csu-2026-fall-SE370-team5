package com.example.splitdish;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class EditItemController {
    private Bill bill;
    private Receipt receipt;
    private ReceiptItem selectedItem;

    @FXML
    private TextField itemNameField;

    @FXML
    private TextField itemPriceField;

    public void setBill(Bill bill) {
        this.bill = bill;
        this.receipt = bill.getReceipt();
    }

    /**
     * Populates the screen with details of the selected user item
     * @param item the receipt item the user selected
     */
    public void setSelectedItem(ReceiptItem item) {
        this.selectedItem = item;
        itemNameField.setText(item.getName());
        itemPriceField.setText(String.format("%.2f", item.getPrice()));
    }

    /**
     * Return to Receipt Review screen and pass bill
     */
    private void returnToReview() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("receipt-review-view.fxml"));
            Scene scene = new Scene(loader.load(), 390,700);
            ReceiptReviewController controller = loader.getController();
            //pass bill
            controller.setBill(bill);
            Stage stage = (Stage) itemNameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Unable to return to Receipt Review");
        }
    }

    @FXML
    private void onSaveClick() {
        if(selectedItem == null) {
            AlertUtils.showError("Missing Item", "No item was selected");
            return;
        }

        String name = itemNameField.getText().trim();
        if(name.isEmpty()) {
            AlertUtils.showError("Invalid Name", "Please enter a name.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(itemPriceField.getText().trim());
            if(!Double.isFinite(price) || price < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Invalid Price", "Please enter a valid, non-negative price.");
            return;
        }

        //Update the existing ReceiptItem
        selectedItem.setName(name);
        selectedItem.setPrice(price);

        receipt.recalculateTotal();

        returnToReview();
    }

    @FXML
    private void onCancelClick() {
        returnToReview();
    }


}
