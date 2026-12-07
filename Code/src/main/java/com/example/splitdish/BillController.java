package com.example.splitdish;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Map;
import java.util.LinkedHashMap;
import javafx.scene.control.ListCell;
import javafx.util.Callback;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.control.Label;
import javafx.geometry.Pos;

public class BillController {

    private Bill bill;

    // Used to perform bill calculations.
    private final BillCalculator calculator = new BillCalculator();

    // Stores each diner's reconciled final amount owed.
    private Map<Diner, Long> dinerTotals = new LinkedHashMap<>();

    @FXML
    private Label grandTotalLabel;

    @FXML
    private ListView<Diner> dinerTotalsListView;

    private final ObservableList<Diner> diners = FXCollections.observableArrayList();

    /**
     * Connects the ListView to the list of diners when JavaFX loads the screen.
     */
    @FXML
    private void initialize() {
        dinerTotalsListView.setItems(diners);
        configureDinerTotalsListView();
    }
    /**
     * Receives the existing Bill, calculates the reconciled
     * diner totals, and populates the ListView.
     *
     * @param bill The Bill containing the completed assignments.
     */
    public void setBill(Bill bill) {

        // Store the existing Bill passed from ItemAssignmentController.
        this.bill = bill;

        // Clear any previous display data.
        diners.clear();
        dinerTotals.clear();

        // Calculate and store each diner's reconciled total.
        dinerTotals = calculator.calculateReconciledTotals(bill);

        // Track the combined total in whole cents.
        long grandTotalCents = 0;

        // Add each diner's reconciled amount.
        // All amounts are already stored in whole cents.
        for (long total : dinerTotals.values()) {
            grandTotalCents += total;
        }

        // Convert the combined total back into dollars.
        double grandTotal = grandTotalCents / 100.0;

        // Display the grand total, including tax and tip.
        grandTotalLabel.setText(
                String.format(java.util.Locale.US, "$%.2f", grandTotal));

        // Populate the observable list with the existing diners.
        diners.addAll(bill.getDiners());
    }

    /**
     * Returns to Receipt Review so the user can edit receipt information.
     * Preserves the existing Bill, diners, and assignments.
     */
    @FXML
    private void onEditReceiptClick() {
        try {
            //Load the Receipt Review screen.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("receipt-review-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 390, 700);

            //Pass the existing Bill to the new controller.
            ReceiptReviewController controller = loader.getController();
            controller.setBill(bill);

            //Display Receipt Review.
            Stage stage = (Stage) dinerTotalsListView.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError(
                    "Navigation Error",
                    "Unable to open Receipt Review."
            );
        }
    }

    /**
     * Returns to Add Diners so the user can add or remove diners.
     * Preserves the existing Bill and its remaining assignments.
     */
    @FXML
    private void onEditDinersClick() {
        try {
            //Load the Add Diners screen.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("diner-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 390, 700);

            //Pass the existing Bill to the new controller.
            DinerController controller = loader.getController();
            controller.setBill(bill);

            //Display Add Diners.
            Stage stage = (Stage) dinerTotalsListView.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError(
                    "Navigation Error",
                    "Unable to open Add Diners."
            );
        }
    }

    /**
     * Returns to Item Assignment so the user can change item assignments.
     * Preserves the existing Bill and OrderShares.
     */
    @FXML
    private void onReassignClick() {
        try {
            //Load the Item Assignment screen.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("item-assignment-view.fxml")
            );

            Scene scene = new Scene(loader.load(), 390, 700);

            //Pass the existing Bill to the new controller.
            ItemAssignmentController controller = loader.getController();
            controller.setBill(bill);

            //Display Item Assignment.
            Stage stage = (Stage) dinerTotalsListView.getScene().getWindow();
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtils.showError(
                    "Navigation Error",
                    "Unable to open Item Assignment."
            );
        }
    }

    /**
     * Configures the ListView to display each diner's name
     * alongside their reconciled final amount owed.
     */
    private void configureDinerTotalsListView() {

        dinerTotalsListView.setCellFactory(
                new Callback<ListView<Diner>, ListCell<Diner>>() {

                    @Override
                    public ListCell<Diner> call(ListView<Diner> listView) {

                        return new ListCell<Diner>() {

                            @Override
                            protected void updateItem(Diner diner, boolean empty) {
                                super.updateItem(diner, empty);

                                // Clear the cell if there is no diner to display.
                                if (empty || diner == null) {
                                    setText(null);
                                    setGraphic(null);
                                    return;
                                }

                                // Create a label containing the diner's name.
                                Label nameLabel = new Label(diner.getName());

                                // Retrieve the diner's reconciled amount in whole cents.
                                long totalCents = dinerTotals.get(diner);

                                // Convert cents into dollars for display.
                                double total = totalCents / 100.0;

                                // Format the amount as dollars with two decimal places.
                                Label totalLabel = new Label(
                                        String.format(java.util.Locale.US, "$%.2f", total));

                                // Place the two labels next to each other.
                                HBox layout = new HBox(10, nameLabel, totalLabel);

                                // Allow the name label to expand so the total
                                // is pushed to the right side of the cell.
                                nameLabel.setMaxWidth(Double.MAX_VALUE);
                                HBox.setHgrow(nameLabel, Priority.ALWAYS);

                                layout.setAlignment(Pos.CENTER_LEFT);

                                // Display our custom layout instead of plain text.
                                setText(null);
                                setGraphic(layout);
                            }
                        };
                    }
                });
    }
}
