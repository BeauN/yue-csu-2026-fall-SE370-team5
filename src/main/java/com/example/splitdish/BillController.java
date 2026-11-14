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

public class BillController {

    private Bill bill;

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
    }

    /**
     * Receives existing Bill and loads its diners into the Summary screen.
     * @param bill the Bill containing the receipt, diners, and assignments.
     */
    public void setBill(Bill bill){
        this.bill = bill;
        //clear previously displayed diners
        diners.clear();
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
}
