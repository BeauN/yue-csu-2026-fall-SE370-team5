package com.example.splitdish;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

public class ReceiptReviewController {
    private Receipt receipt;
    private Bill bill;

    @FXML
    private TextField restaurantNameField;

    @FXML
    private TableView<ReceiptItem> itemTable;

    @FXML
    private TableColumn<ReceiptItem, String> itemColumn;

    @FXML
    private TableColumn<ReceiptItem, Double> priceColumn;

    @FXML
    private TextField taxField;

    @FXML
    private TextField receiptTotalField;

    @FXML
    private TextField tipPercentageField;

    @FXML
    private Button continueButton;

    public void displayReceipt() {
        if(receipt == null) {
            return;
        }
        itemTable.getItems().setAll(receipt.getItems());
        restaurantNameField.setText(receipt.getRestaurantName());
        taxField.setText(String.format("%.2f", receipt.getTax()));
        receiptTotalField.setText(String.format("%.2f", receipt.getTotal()));

        if(bill == null) {
            tipPercentageField.setText("0.00");
        } else {
            tipPercentageField.setText(String.format(java.util.Locale.US, "%.2f", bill.getTipPercentage() * 100));
        }
    }

    public void setBill(Bill bill) {
        this.bill = bill;
        this.receipt = bill.getReceipt();
        displayReceipt();
    }

    //Purpose: Validate the restaurant name, tax, and tip together. If anything is invalid
    //show an error and return false. Otherwise, update and return true.
    private boolean saveReviewFields() {
        if(receipt == null) {
            AlertUtils.showError("Missing Receipt", "No receipt has been loaded.");
            return false;
        }
        String name = restaurantNameField.getText().trim();
        if(name.isEmpty()) {
            AlertUtils.showError("Invalid Restaurant Name", "Restaurant name cannot be empty.");
            return false;
        }
        double tax;
        double tip;

        try{
            tax = Double.parseDouble(taxField.getText().trim());

            //we gotta sanitize the input if the user included a % so we call a helper method
            tip = parseTipPercentage();

            if(!Double.isFinite(tax) || !Double.isFinite(tip) ||
                    tax < 0 || tip < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            AlertUtils.showError("Invalid Amount", "Tax, total, and tip must be valid, non-negative numbers.");
            return false;
        }

        //we validate all three values before setting them, so we don't save a partially invalid receipt
        receipt.setRestaurantName(name);
        receipt.setTax(tax);
        bill.setTipPercentage(tip/100);

        return true;
    }

    /**
     * Reads the tip entered by the user.
     * Removes percent signs and converts the remaining text to a double.
     *
     * @return The tip percentage, such as 20.0 for 20%.
     * @throws NumberFormatException if the input is invalid.
     */
    private double parseTipPercentage() {
        String input = tipPercentageField.getText().trim();
        input = input.replace("%", "").trim();

        return Double.parseDouble(input);
    }

    @FXML
    private void initialize() {
        //setCellValueFactory(new PropertyValueFactory<>("name")) gives object "name" to the PropertyValueFactory.
        //The factory finds and calls getName() (literally adds get to "name").
        //getName() returns "Burger".
        //JavaFX displays "Burger" in the cell.
        itemColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
    }

    @FXML
    private void onNextButtonClick() {
        if (!saveReviewFields()) {
            return;
        }

        // Tax cannot be distributed proportionally if
        // the food subtotal is zero.
        if (receipt.getSubtotal() == 0.0 && receipt.getTax() > 0.0) {
            AlertUtils.showError("Invalid Tax",
                    "The food subtotal must be greater than zero "
                            + "when tax is greater than zero.");
            return;
        }

        //load the Diner window
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("diner-view.fxml")
            );
            Scene scene = new Scene(loader.load(), 390, 700);
            DinerController dinerController = loader.getController();
            dinerController.setBill(bill);
            Stage stage = (Stage)continueButton.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Unable to open the Add Diners screen.");
        }
    }

    @FXML
    private void onAddItemClick() {
        if(!saveReviewFields()) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("add-item-view.fxml"));
            Scene scene = new Scene(loader.load(), 390,700);

            AddItemController controller = loader.getController();
            controller.setBill(bill);

            Stage stage = (Stage) continueButton.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Unable to open Add Item screen.");
        }

    }

    @FXML
    private void onEditItemClick() {
        //Get the ReceiptItem selected in the TableView.
        ReceiptItem selectedItem = itemTable.getSelectionModel().getSelectedItem();

        if(selectedItem == null) {
            AlertUtils.showError("No Item Selected",
                    "Please select an item to edit.");
            return;
        }

        //Save the current Receipt Review fields before leaving the screen
        if(!saveReviewFields()) {
            return;
        }
        //Goto edit screen
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("edit-item-view.fxml"));
            Scene scene = new Scene(loader.load(), 390, 700);
            EditItemController controller = loader.getController();

            //Pass existing Bill and selected ReceiptItem
            controller.setBill(bill);
            controller.setSelectedItem(selectedItem);

            Stage stage = (Stage) itemTable.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Unable to open the Edit Item Screen");
        }
    }

    @FXML
    private void onDeleteItemClick(){
        ReceiptItem selectedItem = itemTable.getSelectionModel().getSelectedItem();

        if(selectedItem == null) {
            AlertUtils.showError("No Item Selected", "Please select an item to delete.");
            return;
        }
        //Ask user to confirm deletion
        boolean confirmed = AlertUtils.showConfirmation("Delete Item",
                "Are you sure you want to delete " + selectedItem.getName() + "?");

        if(!confirmed) {
            return;
        }
        // Retrieve all OrderShares associated with the selected item
        // and remove them from the Bill.
        for (OrderShare share : bill.getSharesForItem(selectedItem)) {
            bill.removeOrderShare(share);
        }

        // Remove the item from the Receipt.
        receipt.removeItem(selectedItem);

        // Remove the item from the TableView.
        itemTable.getItems().remove(selectedItem);

        // Display the recalculated receipt total.
        receiptTotalField.setText(String.format("%.2f", receipt.getTotal()));
    }

    @FXML
    private void onTaxChanged() {
        if(receipt == null) {
            return;
        }

        try{
            double tax = Double.parseDouble(taxField.getText());

            //This checks for values like NaN or infinite which are valid double types but not valid here
            if(!Double.isFinite(tax) || tax < 0) { //what this
                throw new NumberFormatException();
            }

            receipt.setTax(tax);
            taxField.setText(String.format("%.2f", tax));
            receiptTotalField.setText(String.format("%.2f", receipt.getTotal()));

        } catch (NumberFormatException e) {
            //restore the valid number before the user entered a wrong one
            taxField.setText(String.format("%.2f", receipt.getTax()));
            //display error
            AlertUtils.showError("Invalid Tax", "Please entre a valid, non-negative tax amount");
        }
    }


    //Purpose: Validate the percentage entered by the user and save it in Bill
    @FXML
    private void onTipChanged() {
        if(bill == null) {
            return;
        }
        try {
            double tip = parseTipPercentage();
            if(!Double.isFinite(tip) || tip < 0) {
                throw new NumberFormatException();
            }
            bill.setTipPercentage(tip/100);
            tipPercentageField.setText(String.format(java.util.Locale.US, "%.2f", tip));

        } catch (NumberFormatException e) {
            tipPercentageField.setText(String.format(java.util.Locale.US, "%.2f", bill.getTipPercentage() * 100));
            AlertUtils.showError("Invalid Tip", "Please enter a valid, non-negative tip percentage.");
        }

    }
    @FXML void onRestaurantNameChanged() {
        if(receipt == null) {
            return;
        }

        String name = restaurantNameField.getText().trim();

        if (name.isEmpty()) {
            restaurantNameField.setText(receipt.getRestaurantName());
            AlertUtils.showError("Invalid Restaurant Name", "Restaurant name cannot be empty");
            return;
        }

        receipt.setRestaurantName(name);
    }
}
