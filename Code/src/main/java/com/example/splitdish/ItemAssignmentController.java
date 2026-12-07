package com.example.splitdish;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.Button;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListCell;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;

public class ItemAssignmentController {
    private Bill bill;

    @FXML
    private ListView<ReceiptItem> itemListView;

    @FXML
    private Button assignButton;

    @FXML
    private Button continueButton;

    private final ObservableList<ReceiptItem> items =
            FXCollections.observableArrayList();

    /**
     * Tells listView to display all the objects in our items collection
     */
    @FXML
    private void initialize() {
        itemListView.setItems(items);
    }
    public void setBill(Bill bill) {
        this.bill = bill;

        //clear the listView and add all the items
        items.clear();
        items.addAll(bill.getReceipt().getItems());
        //Tells the ListView to use our custom cell factory instead of default one
        //otherwise JavaFX just calls toString on each ReceiptItem
        configureItemListView();

    }

    /**
     * Configures how ReceiptItems are displayed in the ListView.
     *
     * Creates a cell factory that tells JavaFX how to create ListCells.
     * When JavaFX calls updateItem(), each cell displays the item's
     * name, price, and assignment status.
     *
     * The name and status appear on the left, with the price on the right.
     * This method only changes how items are displayed; it does not
     * modify the Receipt or Bill.
     */
    private void configureItemListView() {

        // Tell the ListView how to create the cells that display ReceiptItems.
        itemListView.setCellFactory(

                // A Callback is an object JavaFX calls when it needs a new ListCell.
                // It takes a ListView and returns a ListCell.
                new Callback<ListView<ReceiptItem>, ListCell<ReceiptItem>>() {

                    @Override
                    public ListCell<ReceiptItem> call(ListView<ReceiptItem> listView) {

                        // Create a ListCell that controls how one ReceiptItem appears.
                        return new ListCell<ReceiptItem>() {

                            // JavaFX calls updateItem() when this cell needs to display
                            // a ReceiptItem or when the cell becomes empty.
                            @Override
                            protected void updateItem(ReceiptItem item, boolean empty) {

                                // Let the original ListCell method do its normal work first.
                                super.updateItem(item, empty);

                                // If this cell has no ReceiptItem, clear its contents.
                                // This prevents old information from appearing in empty rows.
                                if (empty || item == null) {
                                    setText(null);
                                    setGraphic(null);
                                    return;
                                }

                                // Create a Label containing the item's name.
                                Label nameLabel = new Label(item.getName());

                                // Create a Label containing the item's price.
                                // String.format displays two decimal places.
                                Label priceLabel = new Label(
                                        String.format("$%.2f", item.getPrice())
                                );

                                // Finding assigned and unassigned items next.
                                BillCalculator calculator = new BillCalculator();
                                String status;

                                // Check whether the item has any assigned diners.
                                if (bill.getSharesForItem(item).isEmpty()) {
                                    status = "Unassigned";
                                }
                                // Check whether the item requires reassignment.
                                else if (calculator.getUnassignedItems(bill).contains(item)) {
                                    status = "Incomplete Assignment";
                                }
                                // Otherwise, the item is fully assigned.
                                else {
                                    status = "Assigned to "
                                            + bill.getSharesForItem(item).size() + " diner(s)";
                                }
                                // Create a Label containing the assignment status.
                                Label statusLabel = new Label(status);

                                // Make the status text smaller and gray.
                                statusLabel.setStyle(
                                        "-fx-text-fill: gray; -fx-font-size: 11px;"
                                );

                                // Create a VBox to stack the name above the status.
                                // The number 3 is the space between the two Labels.
                                VBox details = new VBox(3, nameLabel, statusLabel);

                                // Create an HBox to place the name/status beside the price.
                                // The number 10 is the space between them.
                                HBox layout = new HBox(10, details, priceLabel);

                                // Allow the VBox to take up extra horizontal space.
                                // This pushes the price toward the right side.
                                HBox.setHgrow(details, Priority.ALWAYS);

                                // Vertically center the contents of the HBox.
                                layout.setAlignment(Pos.CENTER_LEFT);

                                // Remove the ListCell's default text display.
                                // We're using our own Labels instead.
                                setText(null);

                                // Display our custom HBox inside the ListCell.
                                setGraphic(layout);
                            }
                        };
                    }
                }
        );
    }

    @FXML
    private void onAssignClick() {
        ReceiptItem selectedItem = itemListView.getSelectionModel().getSelectedItem();
        if(selectedItem == null) {
            AlertUtils.showError("No Item Selected", "Please select an item to assign.");
            return;
        }

        try {
            //Load the Select Diners screen.
            FXMLLoader loader = new FXMLLoader(getClass().getResource("select-diners-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 390, 700);

            //Get the controller associated with select-diners-view which is SelectDinersController
            SelectDinersController controller = loader.getController();

            //Pass the bill and selected ReceiptItem.
            controller.setBill(bill);
            controller.setSelectedItem(selectedItem);

            Stage stage = (Stage) itemListView.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError(
                    "Navigation Error", "Unable to open the Select Diners screen.");
        }
    }

    /**
     * Checks that every receipt item has been assigned before
     * allowing the user to continue to the Summary screen.
     */
    @FXML
    private void onContinueClick() {
        BillCalculator calculator = new BillCalculator();

        //Make sure every item is assigned
        if(!calculator.allItemsFullyAssigned(bill)) {
            AlertUtils.showError("Incomplete Assignment",
                    "Please fully assign every receipt item before continuing.");
            return;
        }
        try {
            //load summary screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("bill-view.fxml"));
            Scene scene = new Scene(loader.load(), 390, 700);

            //Pass the existing bill to the Summary controller
            BillController controller = loader.getController();
            controller.setBill(bill);

            //Display the Summary screen
            Stage stage = (Stage)itemListView.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Unable to open Bill Summary.");
        } catch (IllegalStateException e) {
            // The calculator could not reconcile the diner totals.
            // Display an error and remain on the Item Assignment screen.
            AlertUtils.showError("Calculation Error", e.getMessage());
        }
    }


}


